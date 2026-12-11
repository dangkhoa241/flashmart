package com.khoa.flashmart.event;

public class EventNotFoundException extends RuntimeException {
    public EventNotFoundException(Long eventId) {
        super("Event " + eventId + " not found.");
    }
}
