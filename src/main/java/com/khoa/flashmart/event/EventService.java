package com.khoa.flashmart.event;

import com.khoa.flashmart.event.stock.StockStrategy;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class EventService {
    private final EventRepository repository;
    private final StockStrategy stockStrategy;

    public EventService(EventRepository repository, StockStrategy stockStrategy) {
        this.repository = repository;
        this.stockStrategy = stockStrategy;
    }

    public Event create(String name, int totalSeats, Instant startsAt) {
        Event event = new Event(name, totalSeats, startsAt);
        Event savedEvent = repository.save(event);
        stockStrategy.initialize(savedEvent);
        return savedEvent;
    }

    public void buy(Long eventId) {
        stockStrategy.reserve(eventId);
    }
}
