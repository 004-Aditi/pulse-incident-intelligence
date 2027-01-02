package com.pulse.service;

import com.pulse.dto.EventRequest;
import com.pulse.entity.Event;
import com.pulse.enums.EventType;
import com.pulse.enums.ServiceName;
import com.pulse.enums.Severity;
import com.pulse.exception.DuplicateEventException;
import com.pulse.exception.EventNotFoundException;
import com.pulse.repository.EventRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.pulse.kafka.EventProducer;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock
    private EventRepository eventRepository;

    @Mock
    private EventProducer eventProducer;

    @InjectMocks
    private EventService eventService;

    // Test 1: Successful event ingestion
    @Test
    void shouldSaveEventSuccessfully() {

        EventRequest request = new EventRequest(
                "evt_test_001",
                ServiceName.PAYMENT,
                EventType.REQUEST_FAILED,
                Severity.ERROR,
                Instant.parse("2026-12-26T10:30:00Z"),
                "trace_test_001",
                "Payment database timeout",
                3500);

        when(eventRepository.existsByEventId("evt_test_001"))
                .thenReturn(false);

        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Event savedEvent = eventService.ingestEvent(request);

        assertNotNull(savedEvent);
        assertEquals("evt_test_001", savedEvent.getEventId());
        assertEquals(ServiceName.PAYMENT, savedEvent.getServiceName());
        assertEquals(Severity.ERROR, savedEvent.getSeverity());
        assertEquals(3500, savedEvent.getLatencyMs());

        verify(eventRepository).existsByEventId("evt_test_001");
        verify(eventRepository).save(any(Event.class));
    }

    // Test 2: Duplicate event should throw exception
    @Test
    void shouldThrowExceptionForDuplicateEvent() {

        EventRequest request = new EventRequest(
                "evt_test_001",
                ServiceName.PAYMENT,
                EventType.REQUEST_FAILED,
                Severity.ERROR,
                Instant.parse("2026-12-26T10:30:00Z"),
                "trace_test_001",
                "Payment database timeout",
                3500);

        when(eventRepository.existsByEventId("evt_test_001"))
                .thenReturn(true);

        assertThrows(
                DuplicateEventException.class,
                () -> eventService.ingestEvent(request));

        verify(eventRepository).existsByEventId("evt_test_001");

        verify(eventRepository, never())
                .save(any(Event.class));
    }

    // Test 3: Retrieve an existing event
    @Test
    void shouldReturnEventWhenEventIdExists() {

        Event event = new Event();

        event.setEventId("evt_test_001");
        event.setServiceName(ServiceName.PAYMENT);
        event.setEventType(EventType.REQUEST_FAILED);
        event.setSeverity(Severity.ERROR);
        event.setTimestamp(Instant.parse("2026-12-26T10:30:00Z"));
        event.setTraceId("trace_test_001");
        event.setMessage("Payment database timeout");
        event.setLatencyMs(3500);

        when(eventRepository.findByEventId("evt_test_001"))
                .thenReturn(Optional.of(event));

        Event result = eventService.getEventByEventId("evt_test_001");

        assertNotNull(result);
        assertEquals("evt_test_001", result.getEventId());

        verify(eventRepository).findByEventId("evt_test_001");
    }

    // Test 4: Missing event should throw exception
    @Test
    void shouldThrowExceptionWhenEventDoesNotExist() {

        when(eventRepository.findByEventId("evt_999"))
                .thenReturn(Optional.empty());

        assertThrows(
                EventNotFoundException.class,
                () -> eventService.getEventByEventId("evt_999"));

        verify(eventRepository).findByEventId("evt_999");
    }
}