package com.neuedu.customerservice.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.neuedu.po.customer.Customer;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CustomerDto {

    private Customer customer;


    private LocalDateTime checkInTime;      // 入住时间

    private LocalDateTime contractEndTime;  // 合同到期时间

    private String buildingName;
    private String roomName;
    private String bedNumber;
    private String floorName;

}
