package com.outingco.common.security.revocation;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.consumer.OffsetAndTimestamp;
import org.apache.kafka.common.PartitionInfo;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.errors.WakeupException;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.SmartLifecycle;

/**
 * Feeds {@link RevocationDenylist} from the identity revocation topics.
 *
 * <p>Every instance must see every event (broadcast), so the consumer uses manual partition assignment without a
 * consumer group and commits nothing. At start it replays the window that can still matter
 * ({@code now - replayWindow}, = max token lifetime + skew) via offsets-for-times, so a restarted instance rebuilds its
 * denylist before serving.
 *
 * <p>The first assignment replays from {@code start() - replayWindow} (so events published while the consumer
 * thread was still connecting are not missed); reconnections replay from {@code now - replayWindow}.
 * If the broker is unreachable the denylist simply stops growing: tokens stay bounded by their {@code exp}.
 */
public class RevocationStreamConsumer implements SmartLifecycle {

    private static final Logger log = LoggerFactory.getLogger(RevocationStreamConsumer.class);
    private static final List<String> TOPICS = List.of(IdentityTopics.SESSION_REVOKED, IdentityTopics.USER_ACCESS_CHANGED);
    private static final Duration METADATA_TIMEOUT = Duration.ofSeconds(5);
    private static final Duration PURGE_INTERVAL = Duration.ofMinutes(1);

    private final Map<String, Object> consumerProperties;
    private final RevocationDenylist denylist;
    private final ObjectMapper objectMapper;
    private final Duration replayWindow;
    private final Duration pollTimeout;
    private final Duration retryBackoff;
    private final Clock clock;
    private volatile boolean running;
    private volatile Instant firstReplayAnchor;
    private volatile Thread worker;
    private volatile KafkaConsumer<String, String> consumer;

    public RevocationStreamConsumer(Map<String, Object> kafkaConsumerProperties, String clientId,
                                    RevocationDenylist denylist, ObjectMapper objectMapper, Duration replayWindow,
                                    Duration pollTimeout, Duration retryBackoff, Clock clock) {
        Map<String, Object> props = new HashMap<>(kafkaConsumerProperties);
        props.remove(ConsumerConfig.GROUP_ID_CONFIG);
        props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false);
        props.put(ConsumerConfig.CLIENT_ID_CONFIG, clientId);
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "latest");
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        this.consumerProperties = props;
        this.denylist = denylist;
        this.objectMapper = objectMapper;
        this.replayWindow = replayWindow;
        this.pollTimeout = pollTimeout;
        this.retryBackoff = retryBackoff;
        this.clock = clock;
    }

    @Override
    public void start() {
        running = true;
        firstReplayAnchor = clock.instant();
        worker = new Thread(this::runLoop, "revocation-stream");
        worker.setDaemon(true);
        worker.start();
    }

    @Override
    public void stop() {
        running = false;
        KafkaConsumer<String, String> current = consumer;
        if (current != null) {
            current.wakeup();
        }
        Thread thread = worker;
        if (thread != null) {
            thread.interrupt();
            try {
                thread.join(5_000);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        }
    }

    @Override
    public boolean isRunning() {
        return running;
    }

    private void runLoop() {
        while (running) {
            try (KafkaConsumer<String, String> kafka = new KafkaConsumer<>(consumerProperties)) {
                consumer = kafka;
                assignAndReplay(kafka);
                consume(kafka);
            } catch (WakeupException ex) {
                // stop() requested
            } catch (Exception ex) {
                if (running) {
                    log.warn("Revocation stream unavailable ({}: {}); retrying in {}. Until then revoked tokens are "
                            + "only bounded by their exp", ex.getClass().getSimpleName(), ex.getMessage(), retryBackoff);
                    sleep(retryBackoff);
                }
            } finally {
                consumer = null;
            }
        }
    }

    private void assignAndReplay(KafkaConsumer<String, String> kafka) {
        List<TopicPartition> partitions = new ArrayList<>();
        for (String topic : TOPICS) {
            List<PartitionInfo> infos = kafka.partitionsFor(topic, METADATA_TIMEOUT);
            if (infos == null || infos.isEmpty()) {
                throw new IllegalStateException("topic " + topic + " does not exist yet");
            }
            infos.forEach(info -> partitions.add(new TopicPartition(info.topic(), info.partition())));
        }
        kafka.assign(partitions);
        Instant anchor = firstReplayAnchor != null ? firstReplayAnchor : clock.instant();
        firstReplayAnchor = null;
        long from = anchor.minus(replayWindow).toEpochMilli();
        Map<TopicPartition, Long> query = new HashMap<>();
        partitions.forEach(p -> query.put(p, from));
        Map<TopicPartition, OffsetAndTimestamp> offsets = kafka.offsetsForTimes(query, METADATA_TIMEOUT);
        List<TopicPartition> nothingRecent = new ArrayList<>();
        for (TopicPartition partition : partitions) {
            OffsetAndTimestamp offset = offsets.get(partition);
            if (offset == null) {
                nothingRecent.add(partition);
            } else {
                kafka.seek(partition, offset.offset());
            }
        }
        if (!nothingRecent.isEmpty()) {
            kafka.seekToEnd(nothingRecent);
        }
        log.info("Revocation stream assigned {} partition(s), replaying from {}", partitions.size(), Instant.ofEpochMilli(from));
    }

    private void consume(KafkaConsumer<String, String> kafka) {
        Instant nextPurge = clock.instant().plus(PURGE_INTERVAL);
        while (running) {
            for (ConsumerRecord<String, String> record : kafka.poll(pollTimeout)) {
                apply(record);
            }
            if (clock.instant().isAfter(nextPurge)) {
                denylist.purgeExpired();
                nextPurge = clock.instant().plus(PURGE_INTERVAL);
            }
        }
    }

    /** A malformed record is logged and skipped: one poison message must not block every revocation behind it. */
    void apply(ConsumerRecord<String, String> record) {
        try {
            switch (record.topic()) {
                case IdentityTopics.SESSION_REVOKED ->
                        denylist.apply(objectMapper.readValue(record.value(), SessionRevokedEvent.class));
                case IdentityTopics.USER_ACCESS_CHANGED ->
                        denylist.apply(objectMapper.readValue(record.value(), UserAccessChangedEvent.class));
                default -> log.debug("Ignoring record from {}", record.topic());
            }
        } catch (Exception ex) {
            log.error("Skipping malformed revocation record {}-{}@{}", record.topic(), record.partition(), record.offset(), ex);
        }
    }

    private static void sleep(Duration duration) {
        try {
            Thread.sleep(duration.toMillis());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }
}
