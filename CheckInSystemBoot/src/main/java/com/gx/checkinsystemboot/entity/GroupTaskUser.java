package com.gx.checkinsystemboot.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class GroupTaskUser {
    private Long id;
    private Long groupTaskId;
    private Long userId;
    private Integer completed;
    private LocalDateTime createTime;
}