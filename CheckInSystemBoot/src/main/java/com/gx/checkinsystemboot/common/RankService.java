package com.gx.checkinsystemboot.common;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class RankService {
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    public void addScore(Long userId) {
        redisTemplate.opsForZSet().incrementScore("clock:week:rank", userId, 1);
    }

    public List<Long> getTop10() {
        Set<Object> set = redisTemplate.opsForZSet().reverseRange("clock:week:rank", 0, 9);
        return set.stream().map(o -> (Long) o).toList();
    }
}