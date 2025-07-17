package com.neuedu.po.Dto;

import lombok.Data;

@Data
public class CaregiverStatsDTO {
    private Integer caregiverId;
    private String caregiverName;
    private Integer customerCount;
    private Integer totalProjects;
} 