package com.neuedu.careservice.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.math.BigDecimal;
@Data
public class UpdateProjectDto {

    private Integer id;

    private String name;

    private BigDecimal price;

    private String executionCycle;

    private String executionTimes;

    private String status;
}
