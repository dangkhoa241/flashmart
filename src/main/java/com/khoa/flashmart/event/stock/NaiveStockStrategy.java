package com.khoa.flashmart.event.stock;

import com.khoa.flashmart.event.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "flashmart.stock.strategy", havingValue = "naive")
public class NaiveStockStrategy implements StockStrategy {
    private final EventRepository repository;

    public NaiveStockStrategy(EventRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public void reserve(Long eventId) {
        Event event = repository.findById(eventId)
                .orElseThrow(() -> new EventNotFoundException(eventId));

        event.reserveSeat();
        repository.save(event);
    }
}
