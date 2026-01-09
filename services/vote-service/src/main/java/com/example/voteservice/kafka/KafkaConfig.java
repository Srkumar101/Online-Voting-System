package com.example.voteservice.kafka;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KafkaConfig {
    @Bean
    public NewTopic voteTopic() {
        return new NewTopic("vote-events", 1, (short) 1);
    }

    @Bean
    public NewTopic auditTopic() {
        return new NewTopic("audit-events", 1, (short) 1);
    }

    @Bean
    public NewTopic fraudTopic() {
        return new NewTopic("fraud-events", 1, (short) 1);
    }
}
