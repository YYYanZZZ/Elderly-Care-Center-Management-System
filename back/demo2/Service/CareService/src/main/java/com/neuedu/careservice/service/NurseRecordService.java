package com.neuedu.careservice.service;

import com.neuedu.careservice.dto.CaregiverTaskDTO;
import com.neuedu.po.care.CareRecord;
import com.neuedu.po.care.ClientProjectDetail;
import com.neuedu.po.care.NurseRecord;
import com.neuedu.po.utils.CommonResult;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface NurseRecordService {


    CommonResult getNurseRecordsByCustomerId(Integer customerId, Integer page, Integer size,Integer signal);

    CommonResult deleteNurseRecord(Integer recordId);

    CommonResult getProjectDetailsByCustomerId(Integer customerId);

    CommonResult UpdateProjectDetail(Integer projectId, Integer quantity, LocalDateTime endTime);

    CommonResult DeleteProjectDetail(Integer projectId);

    CommonResult getUnassignedProjects(Integer customerId);

    CommonResult purchaseCareProject(Integer customerId, ClientProjectDetail projectDetail);

    CommonResult addNurseRecord(NurseRecord nurseRecord);

    CommonResult<List<CaregiverTaskDTO>> getCaregiverTasks();
}
