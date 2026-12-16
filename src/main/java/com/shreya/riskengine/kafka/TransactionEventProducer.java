
package com.shreya.riskengine.kafka;

import com.shreya.riskengine.event.TransactionCreatedEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class TransactionEventProducer {

    private static final String TOPIC = "transaction-events";

    private final KafkaTemplate<String, TransactionCreatedEvent> kafkaTemplate;

    @Value("${app.kafka.enabled:true}")
    private boolean kafkaEnabled;

    public TransactionEventProducer(
            KafkaTemplate<String, TransactionCreatedEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(TransactionCreatedEvent event) {

        if (!kafkaEnabled) {
            return;
        }

        kafkaTemplate.send(
                TOPIC,
                event.id().toString(),
                event
        );
    }
}
