package com.gx.checkinsystemboot.service.impl;

import com.gx.checkinsystemboot.service.ClockStatService;
import com.gx.checkinsystemboot.utils.RedisClockUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class ClockStatServiceImpl implements ClockStatService {

    // 注入你配置的 RedisTemplate<String, Object>
    private final RedisTemplate<String, Object> redisTemplate;
    // 注入工具类（替代原 ClockInService 依赖）
    private final RedisClockUtil redisClockUtil;

    private final String KEY_TODAY = "clock:today:";//今日打卡人数
    private final String KEY_MONTH = "clock:month:";//用户月打卡次数
    private final String KEY_LONGEST = "clock:longest:";//最长连续打卡天数

    // ====================== 1. 今日打卡人数 ======================
    @Override
    public long todayClockCount() {
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String key = KEY_TODAY + today;
        Long size = redisTemplate.opsForSet().size(key);
        return size == null ? 0 : size;
    }

    // ====================== 2. 用户当月打卡次数 ======================
    @Override
    public int userMonthCount(Long userId) {
        String month = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
        String key = KEY_MONTH + month + ":" + userId;
        Integer count = (Integer) redisTemplate.opsForValue().get(key);
        return count == null ? 0 : count;
    }

    // ====================== 3. 最长连续天数 ======================
    @Override
    public int getLongest(Long userId) {
        Integer longest = (Integer) redisTemplate.opsForValue().get(KEY_LONGEST + userId);
        return longest == null ? 0 : longest;
    }

    // ====================== 4. 近7天打卡记录（图表） ======================
    @Override
    public Map<String, Boolean> weekRecord(Long userId) {
        Map<String, Boolean> map = new LinkedHashMap<>();
        LocalDate now = LocalDate.now();

        for (int i = 6; i >= 0; i--) {
            LocalDate date = now.minusDays(i);
            String day = date.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
            String key = KEY_TODAY + day;
            Boolean clocked = redisTemplate.opsForSet().isMember(key, userId);
            map.put(date.toString(), Boolean.TRUE.equals(clocked));
        }
        return map;
    }

    // ====================== 【内部调用】打卡时自动统计 ======================
    @Override
    public void autoStat(Long userId) {
        // 当月次数 +1
        String month = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
        String monthKey = KEY_MONTH + month + ":" + userId;
        redisTemplate.opsForValue().increment(monthKey, 1);
        redisTemplate.expire(monthKey, 40, TimeUnit.DAYS);

        // 调用工具类获取连续天数（彻底消除循环依赖）
        int current = redisClockUtil.getContinuousDays(userId);
        int longest = getLongest(userId);
        if (current > longest) {
            redisTemplate.opsForValue().set(KEY_LONGEST + userId, current);
        }
    }
}