package com.khoa.flashmart.ping;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "ping_log")
public class PingLog {

    @Id
    @GeneratedValue(
            strategy = GenerationType.IDENTITY
    )
    private Long id;

    @Column(
            nullable = false
    )
    private Instant createdAt;

    public PingLog(Instant createdAt) {
        this.createdAt = createdAt;
    }

    protected PingLog() {
    }

    public Long getId() {
        return this.id;
    }

    public Instant getCreatedAt() {
        return this.createdAt;
    }
}
