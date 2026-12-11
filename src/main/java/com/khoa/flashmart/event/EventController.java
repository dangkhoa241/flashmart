package com.khoa.flashmart.event;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/api/events")
public class EventController {
    private final EventService service;
    private final EventRepository repository;

    public EventController(EventService service, EventRepository repository) {
        this.service = service;
        this.repository = repository;
    }
    public record CreateEventRequest(String name, int totalSeats, Instant startsAt) {}

    @PostMapping
    public ResponseEntity<Event> create(@RequestBody CreateEventRequest request) {
        Event event = service.create(request.name(), request.totalSeats(), request.startsAt());
        return ResponseEntity.status(HttpStatus.CREATED).body(event);
    }

    @GetMapping("/{id}")
    public Event get(@PathVariable Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EventNotFoundException(id));
    }

    @PostMapping("/{id}/buy")
    public void buy(@PathVariable Long id) {
        service.buy(id);
    }
}
