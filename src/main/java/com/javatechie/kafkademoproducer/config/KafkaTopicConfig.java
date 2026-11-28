package com.javatechie.kafkademoproducer.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic newMsgTopic() {
        return new NewTopic("msg-topic", 3, (short) 1);
    }

    @Bean
    public NewTopic newEventTopic() {
        return new NewTopic("event-topic", 3, (short) 1);
    }
}
