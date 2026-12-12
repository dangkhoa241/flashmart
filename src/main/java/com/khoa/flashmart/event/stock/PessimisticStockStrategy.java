package com.khoa.flashmart.event.stock;

import com.khoa.flashmart.event.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@ConditionalOnProperty(name = "flashmart.stock.strategy", havingValue = "pessimistic")
public class PessimisticStockStrategy implements StockStrategy {
    private final EventRepository repository;

    public PessimisticStockStrategy(EventRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public void reserve(Long eventId) {
        Event event = repository.findByIdForUpdate(eventId)
                .orElseThrow(() -> new EventNotFoundException(eventId));

        event.reserveSeat();
        repository.save(event);
    }
}
