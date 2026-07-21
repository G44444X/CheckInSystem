package com.gx.checkinsystemboot.controller;

import com.gx.checkinsystemboot.common.SysLog;
import com.gx.checkinsystemboot.common.Result;
import com.gx.checkinsystemboot.service.ClockInService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/clock")
@RequiredArgsConstructor
public class ClockInController {

    private final ClockInService clockInService;

    /**
     * 打卡（防重复）
     */
    @SysLog(module = "打卡模块", operation = "用户打卡")
    @GetMapping("/in")
    public Result clockIn(@RequestParam Long userId) {
        boolean success = clockInService.clockIn(userId);
        if (success) {
            return Result.success("打卡成功");
        } else {
            return Result.fail("今日已打卡");
        }
    }

    /**
     * 查询今日是否打卡
     */
    @SysLog(module = "打卡模块", operation = "查询今日打卡状态")
    @GetMapping("/today")
    public Result isTodayClock(@RequestParam Long userId) {
        boolean clocked = clockInService.isTodayClock(userId);
        return Result.success(clocked ? "已打卡" : "未打卡");
    }

    /**
     * 查询连续打卡天数
     */
    @SysLog(module = "打卡模块", operation = "查询连续打卡天数")
    @GetMapping("/continuous")
    public Result getContinuousDays(@RequestParam Long userId) {
        int days = clockInService.getContinuousDays(userId);
        return Result.success("连续打卡 " + days + " 天");
    }
}