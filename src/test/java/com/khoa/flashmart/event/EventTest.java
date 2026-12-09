package com.khoa.flashmart.event;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EventTest {

    @Test
    void newEventHasAllSeatsAvailable() {
        Event event = new Event("Concert", 100, java.time.Instant.now());
        assertEquals(100, event.getAvailableSeats());
    }

    @Test
    void reserveSeatTakesOneSeat() {
        Event event = new Event("Concert", 100, java.time.Instant.now());
        event.reserveSeat();
        assertEquals(99, event.getAvailableSeats());
    }

    @Test
    void reserveSeatWhenSoldOutThrows() {
        Event event = new Event("Concert", 1, java.time.Instant.now());
        event.reserveSeat();
        assertThrows(SoldOutException.class, event::reserveSeat);
        assertEquals(0, event.getAvailableSeats());
    }

    @Test
    void newEventWithZeroSeatsIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Event("Concert", 0, java.time.Instant.now()));
    }
}
