package com.neuedu.po.Dto;

import lombok.Data;

import java.util.List;

@Data
public class CustomerScheduleDTO {
    private Integer customerId;         // 客户ID
    private String customerName;        // 客户姓名
    private List<ProjectScheduleDTO> projectSchedules;    // 项目日程列表
}