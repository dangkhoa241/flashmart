package com.khoa.flashmart.event;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class EventService {
    private final EventRepository repository;

    public EventService(EventRepository repository) {
        this.repository = repository;
    }

    public Event create(String name, int totalSeats, Instant startsAt) {
        Event event = new Event(name, totalSeats, startsAt);
        return repository.save(event);
    }

    @Transactional
    public void buy(Long eventId) {
        Event event = repository.findByIdForUpdate(eventId)
                .orElseThrow(() -> new EventNotFoundException(eventId));
        event.reserveSeat();
    }
}
