package com.outingco.common.security.revocation;

import com.outingco.common.security.session.OutingSecurityProperties;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.config.TopicConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Declares the identity revocation topics (broker auto-create is off). Declared in every service so the topics exist
 * whichever service starts first; Spring's KafkaAdmin creates missing topics at start and leaves existing ones alone.
 */
@Configuration(proxyBeanMethods = false)
public class IdentityTopicsConfig {

    @Bean
    public NewTopic identitySessionRevokedTopic(OutingSecurityProperties properties) {
        return topic(IdentityTopics.SESSION_REVOKED, properties.getRevocation());
    }

    @Bean
    public NewTopic identityUserAccessChangedTopic(OutingSecurityProperties properties) {
        return topic(IdentityTopics.USER_ACCESS_CHANGED, properties.getRevocation());
    }

    private static NewTopic topic(String name, OutingSecurityProperties.Revocation settings) {
        return TopicBuilder.name(name)
                .partitions(settings.getTopicPartitions())
                .replicas(settings.getTopicReplicationFactor())
                .config(TopicConfig.RETENTION_MS_CONFIG, String.valueOf(settings.getTopicRetention().toMillis()))
                .config(TopicConfig.CLEANUP_POLICY_CONFIG, TopicConfig.CLEANUP_POLICY_DELETE)
                .build();
    }
}
