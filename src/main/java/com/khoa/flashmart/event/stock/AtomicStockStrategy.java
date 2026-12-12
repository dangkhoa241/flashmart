package com.khoa.flashmart.event.stock;

import com.khoa.flashmart.event.EventNotFoundException;
import com.khoa.flashmart.event.EventRepository;
import com.khoa.flashmart.event.SoldOutException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "flashmart.stock.strategy", havingValue = "atomic")
public class AtomicStockStrategy implements StockStrategy {
    private final EventRepository repository;

    public AtomicStockStrategy(EventRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public void reserve(Long eventId) {
        int updated = repository.decrementSeats(eventId);

        if (updated == 0) {
            if (!repository.existsById(eventId)) {
                throw new EventNotFoundException(eventId);
            } else {
                throw new SoldOutException(eventId);
            }
        }
    }
}
