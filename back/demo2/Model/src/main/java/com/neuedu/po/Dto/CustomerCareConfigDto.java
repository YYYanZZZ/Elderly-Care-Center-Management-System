package com.neuedu.po.Dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CustomerCareConfigDto {
    private Integer id;                // 客户护理设置表ID
    private Integer customerId;        // 客户ID
    private String customerName;       // 客户姓名
    private Integer levelId;       // 护理级别ID
    private String careLevelName;      // 护理级别名称
    private LocalDateTime startDate;       // 服务天数
    private LocalDateTime  endDate;         // 服务到期时间
} 