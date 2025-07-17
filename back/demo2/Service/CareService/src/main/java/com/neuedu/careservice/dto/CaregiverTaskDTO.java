package com.neuedu.careservice.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CaregiverTaskDTO {
    private String customerName;    // 客户姓名
    private String projectName;     // 项目名称
    private String executionCycle;  // 执行周期（每小时/每天/每周）
    private String executionTimes;  // 执行次数
    private LocalDateTime lastCareTime; // 上次护理时间
    private Boolean needCare;       // 是否需要护理
    private String careStatus;      // 护理状态描述
    private Integer customerId;     // 客户ID
    private Integer projectId;      // 项目ID
    private Integer detailId;       // 项目详情ID
}