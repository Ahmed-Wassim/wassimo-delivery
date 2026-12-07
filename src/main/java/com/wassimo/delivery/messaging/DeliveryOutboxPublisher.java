package com.wassimo.delivery.messaging;

import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;

import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.wassimo.delivery.domain.model.DeliveryOutbox;
import com.wassimo.delivery.domain.repository.DeliveryOutboxRepository;

@Component
public class DeliveryOutboxPublisher {

    private static final int MAX_ATTEMPTS = 10;

    private final DeliveryOutboxRepository outbox;
    private final RabbitTemplate rabbit;

    public DeliveryOutboxPublisher(DeliveryOutboxRepository outbox, RabbitTemplate rabbit) {
        this.outbox = outbox;
        this.rabbit = rabbit;
    }

    @Scheduled(fixedDelay = 1000)
    @Transactional
    public void publishPending() {
        for (DeliveryOutbox row : outbox.findPendingForPublish()) {
            try {
                Message msg = MessageBuilder.withBody(row.getPayload().getBytes(StandardCharsets.UTF_8))
                        .setContentType(MessageProperties.CONTENT_TYPE_JSON)
                        .build();
                rabbit.invoke(operations -> {
                    operations.send(RabbitConfig.EXCHANGE, row.getEventType(), msg);
                    operations.waitForConfirmsOrDie(5_000);
                    return null;
                });
                row.setStatus("published");
                row.setPublishedAt(OffsetDateTime.now());
                row.setLastError(null);
            } catch (RuntimeException e) {
                row.setAttempts(row.getAttempts() + 1);
                row.setLastError(e.getMessage());
                if (row.getAttempts() >= MAX_ATTEMPTS) {
                    row.setStatus("failed");
                } else {
                    row.setNextRetryAt(OffsetDateTime.now().plusSeconds(30));
                }
            }
            outbox.save(row);
        }
    }
}
