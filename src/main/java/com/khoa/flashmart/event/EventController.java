package com.khoa.flashmart.event;

import com.khoa.flashmart.order.Order;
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
    public ResponseEntity<OrderResponse> buy(@PathVariable Long id, @RequestHeader("X-User-Id") String userId) {
        Order order = service.buy(id, userId);

        return ResponseEntity.status(HttpStatus.CREATED).body(new OrderResponse(order.getId(), order.getEventId(), order.getUserId(), order.getCreatedAt()));
    }

    public record OrderResponse(Long orderId, Long eventId, String userId, Instant createdAt) {}
}
