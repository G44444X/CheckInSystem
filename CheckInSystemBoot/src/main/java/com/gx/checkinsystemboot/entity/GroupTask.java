package com.gx.checkinsystemboot.entity;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class GroupTask {
    private Long id;
    private String groupCode;
    private String title;
    private LocalDate startDate;
    private LocalDate endDate;
    private Long creatorId;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}