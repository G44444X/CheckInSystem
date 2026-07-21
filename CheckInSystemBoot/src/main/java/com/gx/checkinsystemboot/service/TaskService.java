package com.gx.checkinsystemboot.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gx.checkinsystemboot.entity.Task;

import java.time.LocalDate;
import java.util.List;

/**
 * 任务服务接口（与实现类完全匹配）
 * 核心：周任务=创建日起7天，月任务=创建日起30天，自动同步到每日任务
 */
public interface TaskService extends IService<Task> { // 继承IService获得基础CRUD能力

    /**
     * 新增任务（支持每日/周/月任务，自动同步周/月任务到每日）
     * @param task 任务实体（包含userId/title/taskType等核心字段）
     * @return 是否创建成功
     */
    boolean addTask(Task task);

    /**
     * 查询指定用户+日期的每日任务（包含原生+从周/月同步的）
     * @param userId 用户ID
     * @param date 要查询的日期
     * @return 每日任务列表
     */
    List<Task> getDailyTaskList(Long userId, LocalDate date);

    /**
     * 查询用户的周/月周期任务（7/30天）
     * @param userId 用户ID
     * @param taskType 任务类型：week/month
     * @return 周/月任务列表
     */
    List<Task> getCycleTaskList(Long userId, String taskType);

    /**
     * 切换每日任务的完成状态（完成/取消）
     * @param taskId 任务ID
     * @param userId 用户ID（校验权限）
     * @return 是否操作成功
     */
    boolean toggleDailyTask(Long taskId, Long userId);

    // 保留你原有接口的方法（兼容历史调用，可选）
    default void addTask(Long userId, String title, LocalDate planDate) {
        Task task = new Task();
        task.setUserId(userId);
        task.setTitle(title);
        task.setTaskType("day"); // 默认创建每日任务
        task.setPlanDate(planDate);
        this.addTask(task);
    }

    default List<Task> getTasksByDate(Long userId, LocalDate date) {
        return this.getDailyTaskList(userId, date);
    }

    default boolean toggleTask(Long userId, Long taskId) {
        return this.toggleDailyTask(taskId, userId);
    }

    default boolean isDayCompleted(Long userId, LocalDate date) {
        // 可选实现：判断指定日期用户是否完成所有每日任务
        List<Task> dailyTasks = getDailyTaskList(userId, date);
        return dailyTasks.stream().allMatch(Task::getCompleted);
    }

    /**
     * 删除任务（原生任务 + 同步的每日任务一起删）
     */
    boolean deleteTask(Long taskId, Long userId);
}