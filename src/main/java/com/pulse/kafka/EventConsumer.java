package com.pulse.kafka;

import com.pulse.entity.Event;
import com.pulse.processing.EventProcessingService;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class EventConsumer {

    private final EventProcessingService eventProcessingService;

    public EventConsumer(EventProcessingService eventProcessingService) {
        this.eventProcessingService = eventProcessingService;
    }

    @KafkaListener(topics = "pulse-events")
    public void consumeEvent(Event event) {

        System.out.println("EVENT RECEIVED FROM KAFKA");

        eventProcessingService.processEvent(event);
    }
}