package com.gx.checkinsystemboot.controller;

import com.gx.checkinsystemboot.entity.Task;
import com.gx.checkinsystemboot.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 任务控制器（适配7天/30天周/月任务）
 */
@RestController
@RequestMapping("/api/task")
@RequiredArgsConstructor
@CrossOrigin // 允许小程序跨域
public class TaskController {

    private final TaskService taskService;

    /**
     * 新增周/月/每日任务
     * 示例请求：{"userId":1,"title":"跑步5公里","taskType":"week", "planDate":"2026-04-28"}
     */
    @PostMapping("/add")
    public Map<String, Object> addTask(@RequestBody Task task) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = taskService.addTask(task);
            result.put("code", success ? 200 : 500);
            result.put("msg", success ? "任务创建成功" : "任务创建失败");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "创建失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 查询指定日期的每日任务（包含同步的7/30天任务）
     */
    @GetMapping("/daily/list")
    public Map<String, Object> getDailyTaskList(
            @RequestParam Long userId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Task> taskList = taskService.getDailyTaskList(userId, date);
            result.put("code", 200);
            result.put("data", taskList);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "查询失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 查询用户的周/月任务（7/30天周期）
     */
    @GetMapping("/cycle/list")
    public Map<String, Object> getCycleTaskList(
            @RequestParam Long userId,
            @RequestParam String taskType) { // week/month
        Map<String, Object> result = new HashMap<>();
        try {
            List<Task> taskList = taskService.getCycleTaskList(userId, taskType);
            result.put("code", 200);
            result.put("data", taskList);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "查询失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 完成/取消每日任务（修复返回值：添加data字段，适配前端）
     */
    @PostMapping("/daily/toggle")
    public Map<String, Object> toggleDailyTask(
            @RequestParam Long taskId,
            @RequestParam Long userId) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = taskService.toggleDailyTask(taskId, userId);
            result.put("code", 200);
            result.put("data", success); // 前端需要这个字段判断打卡状态
            result.put("msg", success ? "操作成功" : "操作失败");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "操作失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 删除任务
     */
    @PostMapping("/delete")
    public Map<String, Object> deleteTask(
            @RequestParam Long taskId,
            @RequestParam Long userId) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = taskService.deleteTask(taskId, userId);
            result.put("code", success ? 200 : 500);
            result.put("msg", success ? "删除成功" : "删除失败");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "删除失败：" + e.getMessage());
        }
        return result;
    }
}