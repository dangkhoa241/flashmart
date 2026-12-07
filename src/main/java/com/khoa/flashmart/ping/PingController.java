package com.khoa.flashmart.ping;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
public class PingController {

    private final PingLogRepository repository;
    private final StringRedisTemplate redis;

    public PingController(PingLogRepository repository, StringRedisTemplate redis) {
        this.repository = repository;
        this.redis = redis;
    }

    @GetMapping("/api/ping")
    public PingResponse ping() {
        // save a new PingLog with the current time (hint: Instant.now())
        PingLog log = new PingLog(Instant.now());
        repository.save(log);

        // increment the Redis key "ping:count" and keep the returned number
        long redisCount = redis.opsForValue().increment("ping:count");

        // count the rows in the table (hint: the repository has a method for it)
        long dbRow = repository.count();

        return new PingResponse(dbRow, redisCount);
    }

    public record PingResponse(long dbRow, long redisCount) {}
}
