package com.outingco.identity.messaging;

import com.outingco.identity.entity.OutboxEvent;
import com.outingco.identity.repository.OutboxEventRepository;
import java.time.Clock;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Ships pending outbox events to Kafka and marks them published. With one identity instance they go out in id order;
 * with several, SKIP LOCKED lets instances work on different batches concurrently, so global order is not guaranteed
 * (consumers do not need it: set insert / max version are order independent). Delivery is at-least-once (a crash
 * between send and commit re-sends); consumers are idempotent. If Kafka is unreachable, events stay pending and are
 * retried on the next run - nothing is lost.
 *
 * <p>The send happens while the outbox rows are locked: this is the relay's own short transaction on the outbox table
 * only (never a business transaction), and it is what keeps several identity instances from sending the same rows.
 */
@Component
public class OutboxRelay {

    private static final Logger log = LoggerFactory.getLogger(OutboxRelay.class);
    private static final int BATCH = 100;

    private final OutboxEventRepository outbox;
    private final KafkaTemplate<String, String> kafka;
    private final TransactionTemplate tx;
    private final Clock clock;
    private final Duration sendTimeout;
    private final Duration retention;

    public OutboxRelay(OutboxEventRepository outbox, KafkaTemplate<String, String> kafka,
                       PlatformTransactionManager transactionManager, Clock clock,
                       @Value("${outingco.auth.outbox.send-timeout:PT5S}") Duration sendTimeout,
                       @Value("${outingco.auth.outbox.retention:P1D}") Duration retention) {
        this.outbox = outbox;
        this.kafka = kafka;
        this.tx = new TransactionTemplate(transactionManager);
        this.clock = clock;
        this.sendTimeout = sendTimeout;
        this.retention = retention;
    }

    @Scheduled(fixedDelayString = "${outingco.auth.outbox.poll-interval-ms:200}")
    public void relay() {
        try {
            BatchResult result;
            do {
                result = tx.execute(status -> relayBatch());
            } while (result != null && result.drainedFullBatch());
        } catch (RuntimeException ex) {
            log.warn("Outbox relay failed ({}); pending revocation events will be retried", ex.toString());
        }
    }

    /**
     * @param sent              events published in this batch
     * @param drainedFullBatch  a full batch was published without failure: there may be more pending right now
     */
    record BatchResult(int sent, boolean drainedFullBatch) {
    }

    /** Stops at the first failure so later events of this batch wait for the earlier ones. */
    BatchResult relayBatch() {
        List<OutboxEvent> pending = outbox.lockPending(BATCH);
        int sent = 0;
        for (OutboxEvent event : pending) {
            try {
                kafka.send(event.getTopic(), event.getMessageKey(), event.getPayload())
                        .get(sendTimeout.toMillis(), TimeUnit.MILLISECONDS);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception ex) {
                log.warn("Kafka send of outbox event {} ({}) failed: {}", event.getEventId(), event.getTopic(), ex.toString());
                break;
            }
            event.markPublished(clock.instant());
            sent++;
        }
        return new BatchResult(sent, sent == pending.size() && sent == BATCH);
    }

    @Scheduled(fixedDelayString = "${outingco.auth.outbox.cleanup-interval-ms:3600000}")
    public void deletePublished() {
        tx.executeWithoutResult(status -> outbox.deletePublishedBefore(clock.instant().minus(retention)));
    }
}
