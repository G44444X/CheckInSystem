package com.gx.checkinsystemboot.utils;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * 打卡相关 Redis 工具类（适配你的 RedisConfig 配置）
 */
@Component
public class RedisClockUtil {

    // 注入你配置的 RedisTemplate<String, Object>
    private final RedisTemplate<String, Object> redisTemplate;
    
    // 常量定义（和原逻辑一致）
    private final String KEY_CONTINUOUS = "clock:continuous:";//连续打卡天数
    private final String KEY_LAST = "clock:last:";//最后一次打卡日期

    // 构造注入（Spring 会自动注入你配置的 RedisTemplate Bean）
    public RedisClockUtil(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * 获取用户连续打卡天数（原 ClockInServiceImpl 的核心逻辑）
     */
    public int getContinuousDays(Long userId) {
        // 直接使用你配置的 RedisTemplate，序列化方式完全匹配
        Integer days = (Integer) redisTemplate.opsForValue().get(KEY_CONTINUOUS + userId);
        return days == null ? 0 : days;
    }

    /**
     * 更新用户连续打卡天数（原 ClockInServiceImpl 的私有方法）
     */
    public void updateContinuousDays(Long userId) {
        String today = LocalDate.now().toString();
        String lastDate = (String) redisTemplate.opsForValue().get(KEY_LAST + userId);

        if (lastDate == null) {
            // 第一次打卡
            redisTemplate.opsForValue().set(KEY_CONTINUOUS + userId, 1);
        } else {
            LocalDate last = LocalDate.parse(lastDate);
            LocalDate now = LocalDate.now();

            if (last.plusDays(1).equals(now)) {
                // 连续打卡，天数+1
                int current = getContinuousDays(userId);
                redisTemplate.opsForValue().set(KEY_CONTINUOUS + userId, current + 1);
            } else if (!last.equals(now)) {
                // 中断打卡，重置为1
                redisTemplate.opsForValue().set(KEY_CONTINUOUS + userId, 1);
            }
        }
        // 记录最后打卡日期
        redisTemplate.opsForValue().set(KEY_LAST + userId, today);
    }
}