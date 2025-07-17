package com.neuedu.customerservice.dto;

import com.neuedu.po.customer.GoOutApply;
import lombok.Data;

@Data
public class GoOutApplyWithCustomerDto {
    private GoOutApply goOutApply;
    private String customerName;
    


}