package com.neu.managerservice.service;
import com.neuedu.po.Dto.CaregiverScheduleDTO;
import com.neuedu.po.Dto.CaregiverStatsDTO;
import com.neuedu.po.utils.CommonResult;

import java.util.List;

public interface CaregiverStatsService {
    List<CaregiverStatsDTO> getCaregiverStats(Integer signal);


}
