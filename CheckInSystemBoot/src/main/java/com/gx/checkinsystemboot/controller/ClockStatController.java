package com.gx.checkinsystemboot.controller;

import com.gx.checkinsystemboot.common.Result;
import com.gx.checkinsystemboot.common.SysLog;
import com.gx.checkinsystemboot.service.ClockStatService;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
@RequestMapping("/stat")
@RequiredArgsConstructor
@Validated
public class ClockStatController {

    private final ClockStatService clockStatService;

    // 今日打卡人数
    @SysLog(module = "统计模块", operation = "获取今日打卡人数")
    @GetMapping("/todayCount")
    public Result todayCount() {
        return Result.success(clockStatService.todayClockCount());
    }

    // 用户当月打卡次数
    @SysLog(module = "统计模块", operation = "获取用户当月打卡次数")
    @GetMapping("/monthCount")
    public Result monthCount(@RequestParam @NotNull Long userId) {
        return Result.success(clockStatService.userMonthCount(userId));
    }

    // 最长连续天数
    @SysLog(module = "统计模块", operation = "获取用户最长连续打卡天数")
    @GetMapping("/longest")
    public Result longest(@RequestParam @NotNull Long userId) {
        return Result.success(clockStatService.getLongest(userId));
    }

    // 近7天打卡记录（图表专用）
    @SysLog(module = "统计模块", operation = "获取近7天打卡记录")
    @GetMapping("/weekRecord")
    public Result weekRecord(@RequestParam @NotNull Long userId) {
        Map<String, Boolean> map = clockStatService.weekRecord(userId);
        return Result.success(map);
    }
}