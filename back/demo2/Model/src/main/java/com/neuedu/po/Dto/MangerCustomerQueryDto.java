package com.neuedu.po.Dto;

import lombok.Data;

@Data
public class MangerCustomerQueryDto {
    private Integer id;    // 客户ID
    private String name;   // 客户姓名
    private String phone;          // 电话
    private Integer age;           // 年龄
    private String status;        // 状态
    private Integer caregiverId;   // 护工ID
    private String caregiverName;  // 护工姓名
    private String isCare;     // 是否护理
    private Integer bedId;         // 床位ID
} 