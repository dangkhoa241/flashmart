package com.khoa.flashmart.order;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long eventId;

    @Column(nullable = false, length = 100)
    private String userId;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    public Order(Long eventId, String userId, Instant createdAt) {
        if (eventId == null) {
            throw new IllegalArgumentException("Event ID cannot be null.");
        }
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("User ID cannot be null or blank.");
        }
        if (createdAt == null) {
            throw new IllegalArgumentException("Creation time cannot be null.");
        }
        this.eventId = eventId;
        this.userId = userId;
        this.createdAt = createdAt;
    }

    protected Order() {
    }

    public Long getId() {
        return this.id;
    }

    public Long getEventId() {
        return this.eventId;
    }

    public String getUserId() {
        return this.userId;
    }

    public Instant getCreatedAt() {
        return this.createdAt;
    }
}
