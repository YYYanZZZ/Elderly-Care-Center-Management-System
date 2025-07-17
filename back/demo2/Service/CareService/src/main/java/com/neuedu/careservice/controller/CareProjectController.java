package com.neuedu.careservice.controller;

import com.neuedu.careservice.dto.UpdateProjectDto;
import com.neuedu.careservice.service.CareProjectService;
import com.neuedu.po.Dto.UpdateBedDto;
import com.neuedu.po.care.ClientProjectDetail;
import com.neuedu.po.utils.CommonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping
public class CareProjectController {
    @Autowired
    CareProjectService careProjectService;
    @RequestMapping("/list-project")
    public CommonResult ListProject (@RequestParam(value = "page", defaultValue = "1") Integer page,
                                       @RequestParam(value = "size", defaultValue = "10") Integer size,
                                       @RequestParam(value = "status", required = false) String status,
                                       @RequestParam(value = "projectName", required = false) String projectName)
    {
        return careProjectService.ListProject(page, size, status, projectName);
    }
    @RequestMapping("/updateproject")
    public CommonResult upDateProject (@RequestBody UpdateProjectDto updateProjectDto)
    {
        return careProjectService.upDataProject(updateProjectDto);
    }
    @RequestMapping("/deleteproject")
    public CommonResult deleteProject (@RequestParam(value = "id") Integer id)
    {
        return careProjectService.DeleteProject(id);
    }
    @RequestMapping("/addproject")
    public CommonResult addProject (@RequestBody UpdateProjectDto updateProjectDto)
    {
        return careProjectService.AddProject(updateProjectDto);
    }
    @RequestMapping("/addprojecttodetail")
    public CommonResult updateOrInsertProjectQuantity (@RequestBody ClientProjectDetail clientProjectDetail)
    {
        return careProjectService.updateOrInsertProjectQuantity(clientProjectDetail);
    }
    @RequestMapping("/by-customer-ids")
    public List<ClientProjectDetail> getProjectsByCustomerIds(@RequestParam("customerIds") List<Integer> customerIds) {
        return careProjectService.getProjectsByCustomerIds(customerIds);
    }
}
