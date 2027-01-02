
package com.pulse.kafka;

import com.pulse.entity.Event;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class EventProducer {

    private static final String TOPIC = "pulse-events";

    private final KafkaTemplate<String, Event> kafkaTemplate;

    public EventProducer(KafkaTemplate<String, Event> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishEvent(Event event) {

        kafkaTemplate.send(
                TOPIC,
                event.getEventId(),
                event);
    }
}
