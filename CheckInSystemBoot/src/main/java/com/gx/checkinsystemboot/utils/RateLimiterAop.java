package com.gx.checkinsystemboot.utils;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Aspect
@Component
public class RateLimiterAop {
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Around("@annotation(rateLimiter)")
    public Object around(ProceedingJoinPoint pjp, RateLimiter rateLimiter) throws Throwable {
        String key = "rate:" + pjp.getSignature().getName();
        Integer count = (Integer) redisTemplate.opsForValue().get(key);
        if (count == null) {
            redisTemplate.opsForValue().set(key, 1, rateLimiter.time(), TimeUnit.SECONDS);
        } else if (count >= rateLimiter.count()) {
            throw new RuntimeException("请求频繁");
        } else {
            redisTemplate.opsForValue().increment(key);
        }
        return pjp.proceed();
    }
}