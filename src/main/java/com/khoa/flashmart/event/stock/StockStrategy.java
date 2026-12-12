package com.khoa.flashmart.event.stock;

import com.khoa.flashmart.event.Event;

public interface StockStrategy {
    void reserve(Long eventId);

    default void initialize(Event event) {
        // optional initialization logic
    }
}
