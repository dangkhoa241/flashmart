package com.khoa.flashmart.event;

import com.khoa.flashmart.event.stock.StockStrategy;
import com.khoa.flashmart.order.Order;
import com.khoa.flashmart.order.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class EventService {
    private final EventRepository repository;
    private final StockStrategy stockStrategy;
    private final OrderRepository orderRepository;

    public EventService(EventRepository repository, StockStrategy stockStrategy, OrderRepository orderRepository) {
        this.repository = repository;
        this.stockStrategy = stockStrategy;
        this.orderRepository = orderRepository;
    }

    public Event create(String name, int totalSeats, Instant startsAt) {
        Event event = new Event(name, totalSeats, startsAt);
        Event savedEvent = repository.save(event);
        stockStrategy.initialize(savedEvent);
        return savedEvent;
    }

    @Transactional
    public Order buy(Long eventId, String userId) {
        stockStrategy.reserve(eventId);
        Order order = new Order(eventId, userId, Instant.now());
        return orderRepository.save(order);
    }
}
