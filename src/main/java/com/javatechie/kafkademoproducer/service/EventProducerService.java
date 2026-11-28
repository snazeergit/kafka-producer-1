package com.javatechie.kafkademoproducer.service;

import com.javatechie.kafkademoproducer.model.Event;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class EventProducerService {

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    public void publishMsg(String msg) {
        kafkaTemplate.send("msg-topic", msg).whenComplete((result, error) -> {
            if (error != null) {
                System.err.println("Failed to publish msg: " + error.getMessage());
                return;
            }
            System.out.println("Published msg: topic=" + result.getRecordMetadata().topic() +
                    ", partition=" + result.getRecordMetadata().partition() +
                    ", offset=" + result.getRecordMetadata().offset());
        });
    }

    public void publishEvent(Event event) {
        kafkaTemplate.send("event-topic", event).whenComplete((result, error) -> {
            if (error != null) {
                System.err.println("Failed to publish event: " + error.getMessage());
                return;
            }
            System.out.println("Published event: topic=" + result.getRecordMetadata().topic() +
                    ", partition=" + result.getRecordMetadata().partition() +
                    ", offset=" + result.getRecordMetadata().offset());
        });
    }
}
