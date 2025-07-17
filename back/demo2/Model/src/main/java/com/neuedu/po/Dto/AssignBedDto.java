package com.neuedu.po.Dto;

import lombok.Data;

import java.math.BigDecimal;
@Data
public class AssignBedDto {
    private  Integer customerId;

    private Integer bedId;
    private  String status;
}
