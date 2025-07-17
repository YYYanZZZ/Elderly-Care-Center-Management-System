package com.neuedu.po.Dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ProjectScheduleDTO {
    private Integer projectId;          // 项目ID
    private String projectName;         // 项目名称
    private String executionCycle;      // 执行周期
    private LocalDateTime lastExecutionTime;  // 上次执行时间
    private LocalDateTime nextExecutionTime;  // 下次执行时间
    private Boolean isOverdue;          // 是否已超期
}