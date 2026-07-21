package com.gx.checkinsystemboot.vo;

import lombok.Data;
import java.time.LocalDate;

@Data
public class GroupTaskUserVO {
    private Long groupTaskId;
    private String title;
    private String groupCode;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer completed;
    private Long creatorId;
}