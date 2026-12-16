
package com.shreya.riskengine.kafka;

import com.shreya.riskengine.entity.ProcessedEvent;
import com.shreya.riskengine.event.TransactionCreatedEvent;
import com.shreya.riskengine.repository.ProcessedEventRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class TransactionEventConsumer {

    private static final Logger log =
            LoggerFactory.getLogger(TransactionEventConsumer.class);

    private final ProcessedEventRepository processedEventRepository;

    public TransactionEventConsumer(
            ProcessedEventRepository processedEventRepository) {
        this.processedEventRepository = processedEventRepository;
    }

    @Transactional
    @KafkaListener(topics = "transaction-events")
    public void consume(TransactionCreatedEvent event) {

        log.info("Received transaction event: {}", event);

        int inserted = processedEventRepository.insertIfAbsent(event.id());

        if (inserted == 0) {
            log.info("Duplicate event detected. Skipping event ID: {}",
                    event.id());
            return;
        }

        log.info("Transaction processed successfully: {}", event.id());
    }
}
