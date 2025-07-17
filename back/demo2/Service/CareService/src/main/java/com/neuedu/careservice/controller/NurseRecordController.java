package com.neuedu.careservice.controller;

import com.neuedu.careservice.dto.CaregiverTaskDTO;
import com.neuedu.careservice.service.NurseRecordService;
import com.neuedu.po.care.CareRecord;
import com.neuedu.po.care.ClientProjectDetail;
import com.neuedu.po.care.NurseRecord;
import com.neuedu.po.utils.CommonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping
public class NurseRecordController {
    @Autowired
    NurseRecordService nurseRecordService;

    @RequestMapping("/record-list")
    CommonResult getNurseRecordsByCustomerId(@RequestParam(value = "customerId") Integer customerId,
                                             @RequestParam(value ="caregiver",defaultValue = "0") Integer signal,
                                             @RequestParam(value = "size", defaultValue = "10") Integer size,
                                             @RequestParam(value = "page", defaultValue = "1") Integer page) {
        return nurseRecordService.getNurseRecordsByCustomerId(customerId, page, size,signal);
    }


    @RequestMapping("/delete-record")
    CommonResult deleteNurseRecord(@RequestParam(value = "id") Integer recordId) {
        return nurseRecordService.deleteNurseRecord(recordId);
    }
    @RequestMapping("/query-ones-project")
    CommonResult getProjectDetailsByCustomerId(@RequestParam(value = "customerId") Integer customerId) {
        return nurseRecordService.getProjectDetailsByCustomerId(customerId);
    }

    @RequestMapping("/project-detail-update")
    CommonResult UpdateProjectDetail(@RequestParam(value = "projectId") Integer projectId,
                                     @RequestParam(value = "quantity") Integer quantity,
                                     @RequestParam(value = "endTime") LocalDateTime endTime) {
        return nurseRecordService.UpdateProjectDetail(projectId, quantity, endTime);
    }

    @RequestMapping("/project-detail-delete")
    CommonResult DeleteProjectDetail(@RequestParam(value = "projectId") Integer projectId) {
        return nurseRecordService.DeleteProjectDetail(projectId);
    }

    @RequestMapping("/project-unassign")
    CommonResult getUnassignedProjects(@RequestParam(value = "customerId") Integer customerId) {
        return nurseRecordService.getUnassignedProjects(customerId);
    }

    @RequestMapping("/purchase")
    public CommonResult purchaseCareProject(
            @RequestParam("customerId") Integer customerId,
            @RequestBody ClientProjectDetail projectDetail) {
        return nurseRecordService.purchaseCareProject(customerId, projectDetail);
    }
    @RequestMapping("/add-nurse-record")
    public CommonResult addNurseRecord(
            @RequestBody NurseRecord careRecord
            )
    {
        return nurseRecordService.addNurseRecord(careRecord);
    }
    @RequestMapping("/tasks")
    public CommonResult<List<CaregiverTaskDTO>> getCaregiverTasks() {
        return nurseRecordService.getCaregiverTasks();
    }

}

