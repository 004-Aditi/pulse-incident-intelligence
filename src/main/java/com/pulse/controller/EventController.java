
package com.pulse.controller;

import com.pulse.dto.EventRequest;
import com.pulse.entity.Event;
import com.pulse.enums.ServiceName;
import com.pulse.service.EventService;
import com.pulse.enums.Severity;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1/events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    // Create a new event
    @PostMapping
    public ResponseEntity<Event> ingestEvent(
            @Valid @RequestBody EventRequest request) {

        Event savedEvent = eventService.ingestEvent(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedEvent);
    }

    // Retrieve an event using its event ID
    @GetMapping("/{eventId}")
    public ResponseEntity<Event> getEventById(
            @PathVariable String eventId) {

        Event event = eventService.getEventByEventId(eventId);

        return ResponseEntity.ok(event);
    }

    @GetMapping
    public ResponseEntity<List<Event>> getAllEvents() {

        List<Event> events = eventService.getAllEvents();

        return ResponseEntity.ok(events);
    }

    @GetMapping("/filter")
    public ResponseEntity<List<Event>> filterEvents(
            @RequestParam(required = false) ServiceName serviceName,
            @RequestParam(required = false) Severity severity,
            @RequestParam(required = false) Instant startTime,
            @RequestParam(required = false) Instant endTime) {

        return ResponseEntity.ok(
                eventService.filterEvents(
                        serviceName,
                        severity,
                        startTime,
                        endTime));
    }
}
