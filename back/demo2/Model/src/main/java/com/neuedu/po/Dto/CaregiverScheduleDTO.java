package com.neuedu.po.Dto;

import lombok.Data;

import java.util.List;

@Data
public class CaregiverScheduleDTO {
    private Integer caregiverId;        // 护工ID
    private String caregiverName;       // 护工姓名
    private List<CustomerScheduleDTO> customerSchedules;  // 客户日程列表
}
