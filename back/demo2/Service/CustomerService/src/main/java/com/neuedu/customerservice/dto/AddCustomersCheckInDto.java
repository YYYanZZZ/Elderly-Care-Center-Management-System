package com.neuedu.customerservice.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.time.LocalDateTime;
@Data
public class AddCustomersCheckInDto {

    private String name;              // 姓名

    private String idCard;            // 身份证号

    private String gender;            // 性别（男/女）

    private Integer age;              // 年龄

    private String phone;             // 联系电话

    private String familyContact;     // 家属联系方式

    private String bloodType;         // 血型

    private Integer bedId;               // 关联床位ID


    private LocalDateTime checkInTime;      // 入住时间
    private LocalDateTime contractEndTime;  // 合同到期时间
}
