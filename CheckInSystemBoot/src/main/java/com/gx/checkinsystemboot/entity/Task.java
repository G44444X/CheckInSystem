package com.gx.checkinsystemboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 打卡任务实体类（周=创建日起7天，月=创建日起30天）
 */
@Data
@TableName("task")
public class Task {
    @TableId(type = IdType.AUTO)
    private Long id;                // 主键ID
    private Long userId;            // 用户ID
    private String title;           // 任务标题
    private String taskType;        // 任务类型：day/week/month
    private Long sourceTaskId;      // 同步来源ID（0=原生）
    private LocalDate startDate;    // 任务开始日期（创建日）
    private LocalDate endDate;      // 任务结束日期（7/30天终点）
    private LocalDate planDate;     // 计划日期（每日任务=具体日期；周/月=startDate）
    private Boolean completed;      // 是否完成
    private LocalDateTime createTime; // 创建时间
    private LocalDateTime updateTime; // 更新时间
}