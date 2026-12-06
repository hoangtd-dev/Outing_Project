package com.outingco.common.security.revocation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.outingco.common.security.session.JwtSessionIntrospector;
import com.outingco.common.security.session.OutingSecurityProperties;
import com.outingco.common.security.token.AccessTokenVerifier;
import com.outingco.common.security.token.TestTokens;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;

/**
 * Denylist fed through a real Kafka broker (Testcontainers): replay at start, live revocation, poison record,
 * end-to-end with {@link JwtSessionIntrospector}, and broker gone -> still-valid tokens keep working (A-218).
 */
@Testcontainers(disabledWithoutDocker = true)
class RevocationStreamKafkaTest {

    private static final Duration EVENT_WAIT = Duration.ofSeconds(10);
    private static final TestTokens.Key KEY = TestTokens.newKey("k1");
    private static final ObjectMapper JSON = new ObjectMapper().registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    private static KafkaContainer kafka;
    private static KafkaProducer<String, String> producer;

    @BeforeAll
    static void startKafka() throws Exception {
        kafka = new KafkaContainer("apache/kafka:3.8.0").withEnv("KAFKA_AUTO_CREATE_TOPICS_ENABLE", "false");
        kafka.start();
        OutingSecurityProperties properties = new OutingSecurityProperties();
        IdentityTopicsConfig topics = new IdentityTopicsConfig();
        try (AdminClient admin = AdminClient.create(Map.of("bootstrap.servers", kafka.getBootstrapServers()))) {
            admin.createTopics(List.of(topics.identitySessionRevokedTopic(properties),
                    topics.identityUserAccessChangedTopic(properties))).all().get();
        }
        Properties props = new Properties();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers());
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        producer = new KafkaProducer<>(props);
    }

    @AfterAll
    static void stopKafka() {
        if (producer != null) {
            producer.close(Duration.ofSeconds(1));
        }
        if (kafka != null) {
            kafka.stop();
        }
    }

    private static void publish(String topic, String userId, Object event) throws Exception {
        String value = event instanceof String raw ? raw : JSON.writeValueAsString(event);
        producer.send(new ProducerRecord<>(topic, userId, value)).get();
    }

    private static SessionRevokedEvent revoked(String userId, String sessionId) {
        return new SessionRevokedEvent(UUID.randomUUID().toString(), Instant.now(), userId, List.of(sessionId), "LOGOUT");
    }

    private record Instance(RevocationDenylist denylist, RevocationStreamConsumer consumer, JwtSessionIntrospector introspector) {
    }

    private static Instance startInstance() {
        RevocationDenylist denylist = new RevocationDenylist(Duration.ofMinutes(16), Clock.systemUTC());
        RevocationStreamConsumer consumer = new RevocationStreamConsumer(
                Map.of("bootstrap.servers", kafka.getBootstrapServers()), "it-revocation", denylist, JSON,
                Duration.ofMinutes(16), Duration.ofMillis(200), Duration.ofMillis(500), Clock.systemUTC());
        consumer.start();
        AccessTokenVerifier verifier = new AccessTokenVerifier(KEY.resolver(), TestTokens.ISSUER, Duration.ofSeconds(30),
                Duration.ofMinutes(15), Clock.systemUTC());
        return new Instance(denylist, consumer, new JwtSessionIntrospector(verifier, denylist));
    }

    @Test
    void denylistFollowsTheTopicsAndFailsClosedWhenTheBrokerIsGone() throws Exception {
        // published before the service instance starts -> must be replayed
        publish(IdentityTopics.SESSION_REVOKED, "5", revoked("5", "s-old"));
        Instance service = startInstance();
        try {
            String oldToken = TestTokens.token(KEY).user("5").session("s-old").sign();
            String liveToken = TestTokens.token(KEY).user("5").session("s-live").sign();
            await().atMost(Duration.ofSeconds(30)).until(() -> service.introspector().introspect(oldToken).isEmpty());
            assertThat(service.introspector().introspect(liveToken)).isPresent();

            // live revocation, after a poison record that must not block the stream
            publish(IdentityTopics.SESSION_REVOKED, "5", "{not json");
            publish(IdentityTopics.SESSION_REVOKED, "5", revoked("5", "s-live"));
            await().atMost(EVENT_WAIT).until(() -> service.introspector().introspect(liveToken).isEmpty());

            // permission change: tokens with an older access version are refused, newer ones accepted
            String v0 = TestTokens.token(KEY).user("8").version(0).sign();
            String v1 = TestTokens.token(KEY).user("8").version(1).sign();
            publish(IdentityTopics.USER_ACCESS_CHANGED, "8",
                    new UserAccessChangedEvent(UUID.randomUUID().toString(), Instant.now(), "8", 1, "PERMISSIONS_CHANGED"));
            await().atMost(EVENT_WAIT).until(() -> service.introspector().introspect(v0).isEmpty());
            assertThat(service.introspector().introspect(v1)).isPresent();

            // a second instance started now rebuilds the same denylist from the topics
            Instance restarted = startInstance();
            try {
                await().atMost(Duration.ofSeconds(30)).until(() -> restarted.introspector().introspect(liveToken).isEmpty());
                assertThat(restarted.introspector().introspect(v0)).isEmpty();
                assertThat(restarted.introspector().introspect(v1)).isPresent();
            } finally {
                restarted.consumer().stop();
            }

            // broker gone: still-valid tokens keep working (bounded by exp, A-218); known-revoked tokens stay refused
            kafka.stop();
            Thread.sleep(3_000);
            assertThat(service.introspector().introspect(v1)).isPresent();
            assertThat(service.introspector().introspect(liveToken)).isEmpty();
        } finally {
            service.consumer().stop();
        }
    }
}
