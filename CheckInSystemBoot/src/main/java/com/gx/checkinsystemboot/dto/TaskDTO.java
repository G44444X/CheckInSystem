package com.gx.checkinsystemboot.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class TaskDTO {
    private String title;
    private LocalDate planDate;
}