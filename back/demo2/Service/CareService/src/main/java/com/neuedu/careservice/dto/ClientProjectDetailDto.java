package com.neuedu.careservice.dto;

import com.neuedu.po.care.ClientProjectDetail;
import lombok.Data;

@Data
public class ClientProjectDetailDto {
    private ClientProjectDetail clientProjectDetail;
    private String ProjectName;
    private String executionCycle;
    private String executionTimes;
}
