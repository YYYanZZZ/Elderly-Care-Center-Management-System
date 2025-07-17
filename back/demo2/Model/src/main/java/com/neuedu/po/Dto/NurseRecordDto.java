package com.neuedu.po.Dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class NurseRecordDto {
    private Integer id;                // 护理记录ID
    private Integer caregiverId;       // 护工ID
    private String caregiverName;      // 护工姓名
    private String recordTime;         // 记录时间
    private LocalDateTime careStartTime; // 护理开始时间
    private LocalDateTime careEndTime;   // 护理结束时间
    private Integer detailId;          // 项目详情ID
    private Integer quantity;          // 数量
    private Integer customerId;        // 客户ID
    private String customerName;       // 客户姓名
    private String projectName;        // 项目名称
    private String mark;              // 备注信息
} 