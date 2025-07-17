package com.neuedu.po.Dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class UpdateBedDto {
    private  Integer id;
    private BigDecimal price;
    private  Integer Status;
}
