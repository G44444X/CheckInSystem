package com.gx.checkinsystemboot.utils;

import com.gx.checkinsystemboot.entity.Task;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 周（7天）/月（30天）任务同步到每日任务的工具类
 * 重构：只构建每日任务列表，不保存，避免循环依赖
 */
@Component
// 移除@RequiredArgsConstructor，因为不再依赖TaskService
public class TaskSyncUtil {

    /**
     * 构建周任务对应的每日任务列表（不保存，只返回）
     * @param weekTask 周任务
     * @return 7天的每日任务列表
     */
    public List<Task> buildWeekDailyTasks(Task weekTask) {
        // 1. 校验周任务的时间范围（必须是7天）
        LocalDate start = weekTask.getStartDate();
        LocalDate end = weekTask.getEndDate();
        if (start.plusDays(6).isAfter(end)) {
            throw new RuntimeException("周任务必须是创建日起连续7天");
        }

        // 2. 遍历7天周期，生成每日任务
        List<Task> dailyTaskList = new ArrayList<>();
        LocalDate currentDate = start;
        while (!currentDate.isAfter(end)) {
            Task dailyTask = buildDailyTask(weekTask, currentDate);
            dailyTaskList.add(dailyTask);
            currentDate = currentDate.plusDays(1);
        }
        return dailyTaskList;
    }

    /**
     * 构建月任务对应的每日任务列表（不保存，只返回）
     * @param monthTask 月任务
     * @return 30天的每日任务列表
     */
    public List<Task> buildMonthDailyTasks(Task monthTask) {
        // 1. 校验月任务的时间范围（必须是30天）
        LocalDate start = monthTask.getStartDate();
        LocalDate end = monthTask.getEndDate();
        if (start.plusDays(29).isAfter(end)) {
            throw new RuntimeException("月任务必须是创建日起连续30天");
        }

        // 2. 遍历30天周期，生成每日任务
        List<Task> dailyTaskList = new ArrayList<>();
        LocalDate currentDate = start;
        while (!currentDate.isAfter(end)) {
            Task dailyTask = buildDailyTask(monthTask, currentDate);
            dailyTaskList.add(dailyTask);
            currentDate = currentDate.plusDays(1);
        }
        return dailyTaskList;
    }

    /**
     * 构建同步的每日任务
     * @param sourceTask 原周/月任务
     * @param planDate 每日任务的计划日期
     */
    private Task buildDailyTask(Task sourceTask, LocalDate planDate) {
        Task dailyTask = new Task();
        dailyTask.setUserId(sourceTask.getUserId());
        dailyTask.setTitle(sourceTask.getTitle());
        dailyTask.setTaskType("day"); // 任务类型=每日
        dailyTask.setSourceTaskId(sourceTask.getId()); // 关联原周/月任务
        dailyTask.setStartDate(sourceTask.getStartDate()); // 继承原任务开始日期
        dailyTask.setEndDate(sourceTask.getEndDate()); // 继承原任务结束日期
        dailyTask.setPlanDate(planDate); // 计划日期=当前遍历的日期
        dailyTask.setCompleted(false); // 默认未完成
        return dailyTask;
    }
}