package com.gx.checkinsystemboot.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gx.checkinsystemboot.entity.Task;
import com.gx.checkinsystemboot.mapper.TaskMapper;
import com.gx.checkinsystemboot.service.TaskService;
import com.gx.checkinsystemboot.utils.TaskSyncUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskServiceImpl extends ServiceImpl<TaskMapper, Task> implements TaskService {

    private final TaskMapper taskMapper;
    private final TaskSyncUtil taskSyncUtil;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addTask(Task task) {
        if (task.getUserId() == null || task.getTitle() == null || task.getTaskType() == null) {
            throw new RuntimeException("用户ID、任务标题、任务类型不能为空");
        }

        // 自动使用创建时间（前端已传正确的今天）
        if (task.getStartDate() == null) {
            task.setStartDate(task.getPlanDate());
        }

        // 计算周期
        if ("week".equals(task.getTaskType())) {
            task.setEndDate(task.getStartDate().plusDays(6));
        } else if ("month".equals(task.getTaskType())) {
            task.setEndDate(task.getStartDate().plusDays(29));
        } else {
            task.setEndDate(task.getPlanDate());
        }

        task.setSourceTaskId(0L);
        task.setCompleted(false);

        boolean saveSuccess = this.save(task);
        if (!saveSuccess) return false;

        // 同步子任务
        if ("week".equals(task.getTaskType())) {
            List<Task> list = taskSyncUtil.buildWeekDailyTasks(task);
            this.saveBatch(list);
        } else if ("month".equals(task.getTaskType())) {
            List<Task> list = taskSyncUtil.buildMonthDailyTasks(task);
            this.saveBatch(list);
        }

        return true;
    }

    @Override
    public List<Task> getDailyTaskList(Long userId, LocalDate date) {
        return taskMapper.selectList(new LambdaQueryWrapper<Task>()
                .eq(Task::getUserId, userId)
                .eq(Task::getTaskType, "day")
                .eq(Task::getPlanDate, date)
                .orderByDesc(Task::getCreateTime));
    }

    @Override
    public List<Task> getCycleTaskList(Long userId, String taskType) {
        return taskMapper.selectList(new LambdaQueryWrapper<Task>()
                .eq(Task::getUserId, userId)
                .eq(Task::getTaskType, taskType)
                .orderByDesc(Task::getStartDate));
    }

    @Override
    @Transactional
    public boolean toggleDailyTask(Long taskId, Long userId) {
        Task task = this.getById(taskId);
        if (task == null || !userId.equals(task.getUserId())) {
            throw new RuntimeException("无权操作");
        }
        task.setCompleted(!task.getCompleted());
        return this.updateById(task);
    }

    @Override
    @Transactional
    public boolean deleteTask(Long taskId, Long userId) {
        Task task = this.getById(taskId);
        if (task == null || !userId.equals(task.getUserId())) {
            throw new RuntimeException("无权删除");
        }
        this.removeById(taskId);
        this.remove(new LambdaQueryWrapper<Task>().eq(Task::getSourceTaskId, taskId));
        return true;
    }
}