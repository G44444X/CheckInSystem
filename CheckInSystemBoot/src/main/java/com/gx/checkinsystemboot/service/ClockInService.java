package com.gx.checkinsystemboot.service;

public interface ClockInService {
    // 用户执行签到，返回true=签到成功，false=今日已签到
    boolean clockIn(Long userId);
    // 判断用户今天有没有签到
    boolean isTodayClock(Long userId);
    // 获取当前连续签到天数
    int getContinuousDays(Long userId);
}