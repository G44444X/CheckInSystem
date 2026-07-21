package com.gx.checkinsystemboot.service;

import java.util.Map;

/**
 * 签到统计业务接口
 * 负责签到相关统计数据查询、签到后自动同步持久化统计信息
 * 区分于ClockInService：前者处理实时签到逻辑(Redis)，本接口处理统计查询与数据落库(MySQL)
 */
public interface ClockStatService {

    /**
     * 查询今日全平台签到总人数
     * @return 今日签到用户总数
     */
    long todayClockCount();

    /**
     * 查询用户当前自然月累计签到天数
     * @param userId 用户ID
     * @return 当月签到总次数
     */
    int userMonthCount(Long userId);

    /**
     * 查询用户历史最长连续签到天数
     * @param userId 用户ID
     * @return 账号有史以来最长连续签到纪录
     */
    int getLongest(Long userId);

    /**
     * 获取用户本周7天签到记录
     * @param userId 用户ID
     * @return Map key:日期字符串yyyyMMdd，value:true已签到/false未签到
     */
    Map<String, Boolean> weekRecord(Long userId);

    /**
     * 签到成功后自动更新统计数据（持久化入库）
     * 执行逻辑：当月签到次数+1、更新最长连续签到记录、更新数据库统计表
     * @param userId 本次签到用户ID
     */
    void autoStat(Long userId);
}