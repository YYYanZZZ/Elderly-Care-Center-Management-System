package com.neuedu.careservice.service;

import com.neuedu.careservice.dto.UpdateProjectDto;
import com.neuedu.po.Dto.UpdateBedDto;
import com.neuedu.po.care.ClientProjectDetail;
import com.neuedu.po.utils.CommonResult;

import java.util.List;

public interface CareProjectService {
    CommonResult ListProject(Integer page, Integer size, String status, String projectName);

    CommonResult upDataProject(UpdateProjectDto updateProjectDto);

    CommonResult DeleteProject(Integer id);

    CommonResult AddProject(UpdateProjectDto updateProjectDto);

    CommonResult updateOrInsertProjectQuantity(ClientProjectDetail clientProjectDetail);

    List<ClientProjectDetail> getProjectsByCustomerIds(List<Integer> customerIds);
}
