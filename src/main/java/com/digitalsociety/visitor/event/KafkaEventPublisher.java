package com.digitalsociety.visitor.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class KafkaEventPublisher {

    private final KafkaTemplate<String, VisitorEvent> kafkaTemplate;

    @Value("${kafka.topics.visitor-created}")
    private String visitorCreatedTopic;

    @Value("${kafka.topics.visitor-approved}")
    private String visitorApprovedTopic;

    @Value("${kafka.topics.visitor-rejected}")
    private String visitorRejectedTopic;

    @Value("${kafka.topics.visitor-checked-in}")
    private String visitorCheckedInTopic;

    @Value("${kafka.topics.visitor-checked-out}")
    private String visitorCheckedOutTopic;

    @Value("${kafka.topics.visitor-time-extended}")
    private String visitorTimeExtendedTopic;

    @Value("${kafka.topics.visitor-auto-checked-out}")
    private String visitorAutoCheckedOutTopic;

    public void publishVisitorCreated(VisitorEvent event) {
        publish(visitorCreatedTopic, event);
    }

    public void publishVisitorApproved(VisitorEvent event) {
        publish(visitorApprovedTopic, event);
    }

    public void publishVisitorRejected(VisitorEvent event) {
        publish(visitorRejectedTopic, event);
    }

    public void publishVisitorCheckedIn(VisitorEvent event) {
        publish(visitorCheckedInTopic, event);
    }

    public void publishVisitorCheckedOut(VisitorEvent event) {
        publish(visitorCheckedOutTopic, event);
    }

    public void publishVisitorTimeExtended(VisitorEvent event) {
        publish(visitorTimeExtendedTopic, event);
    }

    public void publishVisitorAutoCheckedOut(VisitorEvent event) {
        publish(visitorAutoCheckedOutTopic, event);
    }

    private void publish(String topic, VisitorEvent event) {
        try {
            kafkaTemplate.send(topic, String.valueOf(event.getVisitorId()), event)
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            log.error("Failed to publish event {} to topic {}: {}",
                                    event.getEventType(), topic, ex.getMessage());
                        } else {
                            log.info("Published event {} to topic {} at offset {}",
                                    event.getEventType(), topic,
                                    result.getRecordMetadata().offset());
                        }
                    });
        } catch (Exception e) {
            log.error("Error publishing to Kafka topic {}: {}", topic, e.getMessage());
        }
    }
}