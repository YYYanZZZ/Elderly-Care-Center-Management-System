package com.neuedu.customerservice.dto;

import com.neuedu.po.customer.CheckOutApply;
import lombok.Data;

@Data
public class CheckOutApplyWithCustomerDto {
    private CheckOutApply checkOutApply;
    private String customerName;
    private String status;
}
