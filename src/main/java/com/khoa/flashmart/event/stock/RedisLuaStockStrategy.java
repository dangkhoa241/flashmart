package com.khoa.flashmart.event.stock;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;
import com.khoa.flashmart.event.*;
import java.util.List;

@Component
@ConditionalOnProperty(name = "flashmart.stock.strategy", havingValue = "redis-lua")
public class RedisLuaStockStrategy implements StockStrategy{
    private static final RedisScript<Long> RESERVE_SCRIPT =
            RedisScript.of(new ClassPathResource("lua/reserve-seat.lua"), Long.class);

    private final StringRedisTemplate redis;

    public RedisLuaStockStrategy(StringRedisTemplate redis) {
        this.redis = redis;
    }

    private String stockKey(Long eventId) {
        return "event:" + eventId + ":stock";
    }

    @Override
    public void reserve(Long eventId) {
        Long result = redis.execute(RESERVE_SCRIPT, List.of(stockKey(eventId)));
        if (result == -1) {
            throw new EventNotFoundException(eventId);
        } else if (result == 0) {
            throw new SoldOutException(eventId);
        }
    }

    @Override
    public void initialize(Event event) {
        redis.opsForValue().set(stockKey(event.getId()), String.valueOf(event.getAvailableSeats()));
    }
}
