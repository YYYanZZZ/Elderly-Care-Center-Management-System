package com.neu.managerservice.controller;

import com.neu.managerservice.service.CaregiverStatsService;
import com.neuedu.po.Dto.CaregiverScheduleDTO;
import com.neuedu.po.Dto.CaregiverStatsDTO;
import com.neuedu.po.utils.CommonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping
public class ManagerController {
    @Autowired
    private CaregiverStatsService caregiverStatsService;

    @RequestMapping("/caregivers")
    public List<CaregiverStatsDTO> getCaregiverStats(@RequestParam(value="signal" ,defaultValue = "0") Integer signal) {
        return caregiverStatsService.getCaregiverStats(signal);
    }
    /**
     * 更新客户的护工分配
     * @param customerId 客户ID
     * @param caregiverId 护工ID
     * @return 更新结果
     */

}
