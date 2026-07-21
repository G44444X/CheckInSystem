package com.gx.checkinsystemboot.service.impl;

import com.gx.checkinsystemboot.service.ClockInService;
import com.gx.checkinsystemboot.service.ClockStatService;
import com.gx.checkinsystemboot.utils.RedisClockUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class ClockInServiceImpl implements ClockInService {

    // 注入你配置的 RedisTemplate<String, Object>
    private final RedisTemplate<String, Object> redisTemplate;
    private final ClockStatService statService;
    // 注入工具类
    private final RedisClockUtil redisClockUtil;

    private final String KEY_TODAY = "clock:today:";//今天谁打卡

    /**
     * 用户打卡（防重复）
     */
    @Override
    public boolean clockIn(Long userId) {
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String keyToday = KEY_TODAY + today;

        // 防重复：已打卡则返回false（使用你的 RedisTemplate）
        Boolean hasClock = redisTemplate.opsForSet().isMember(keyToday, userId);
        if (Boolean.TRUE.equals(hasClock)) {
            return false;
        }

        // 加入今日打卡集合
        redisTemplate.opsForSet().add(keyToday, userId);
        redisTemplate.expire(keyToday, 2, TimeUnit.DAYS);

        // 调用工具类更新连续天数
        redisClockUtil.updateContinuousDays(userId);

        // 自动统计月次数 + 最长连续
        statService.autoStat(userId);
        return true;
    }

    /**
     * 查询今日是否打卡
     */
    @Override
    public boolean isTodayClock(Long userId) {
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String keyToday = KEY_TODAY + today;
        return Boolean.TRUE.equals(redisTemplate.opsForSet().isMember(keyToday, userId));
    }

    /**
     * 查询连续打卡天数（委托给工具类）
     */
    @Override
    public int getContinuousDays(Long userId) {
        return redisClockUtil.getContinuousDays(userId);
    }
}