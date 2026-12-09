package com.khoa.flashmart.event;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "events")
public class Event {
    @Id
    @GeneratedValue(
            strategy = GenerationType.IDENTITY
    )
    private Long id;

    @Column(
            nullable = false,
            length = 200
    )
    private String name;

    @Column(
            nullable = false,
            updatable = false
    )
    private int totalSeats;

    @Column(
            nullable = false
    )
    private int availableSeats;

    @Column(
            nullable = false
    )
    private Instant startsAt;

    protected Event () {}

    public Event(String name, int totalSeats, Instant startsAt) {
        if (totalSeats <= 0) {
            throw new IllegalArgumentException("Total seats cannot be negative.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Event name cannot be null or blank.");
        }
        if (startsAt == null) {
            throw new IllegalArgumentException("Event start time cannot be null.");
        }
        this.name = name;
        this.totalSeats = totalSeats;
        this.availableSeats = totalSeats;
        this.startsAt = startsAt;
    }

    public void reserveSeat() {
        if (availableSeats <= 0) {
            throw new SoldOutException(id);
        }
        availableSeats--;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getTotalSeats() {
        return totalSeats;
    }

    public int getAvailableSeats() {
        return availableSeats;
    }

    public Instant getStartsAt() {
        return startsAt;
    }
}
