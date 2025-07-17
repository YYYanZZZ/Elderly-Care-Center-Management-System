package com.neuedu.careservice.controller;

import com.neuedu.careservice.service.CustomerCareConfigService;
import com.neuedu.po.Dto.CustomerCareConfigDto;
import com.neuedu.po.care.ClientAdditionProject;
import com.neuedu.po.care.CustomerCareConfig;
import com.neuedu.po.utils.CommonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping
public class CustomerCareConfigController {
    @Autowired
    CustomerCareConfigService customerCareConfigService;
    @RequestMapping("/list-customer")
    public CommonResult listCustomer(
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "size", defaultValue = "10") Integer size,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "signal", defaultValue = "0") Integer signal) {
        return customerCareConfigService.listCustomerConfigs(page, size, name,signal);
    }
    @RequestMapping("/update-customer-level")
    public CommonResult updateOrSaveCustomerConfig(@RequestBody  CustomerCareConfigDto configDto)
    {
        return customerCareConfigService.updateOrSaveCustomerConfig(configDto);
    }
    @RequestMapping("/add-additional")
    public CommonResult addAdditionalProject(@RequestBody ClientAdditionProject clientAdditionProject)
    {
        return customerCareConfigService.addClientAdditionProject(clientAdditionProject);
    }
    @RequestMapping("/add-list")
    public CommonResult listAdditionalProject(@RequestParam("customerId") Integer customerId,
                                              @RequestParam(value = "page", defaultValue = "1") Integer page,
                                              @RequestParam(value = "size", defaultValue = "10") Integer size)
    {
        return customerCareConfigService.listAdditionalProject(customerId,page,size);
    }
    @RequestMapping("/add-delete")
    public CommonResult deleteAdditionalProject(@RequestParam("Id") Integer Id)
    {
        return customerCareConfigService.deleteAdditionalProject(Id);
    }
    @RequestMapping("/delete-level")
    public CommonResult deleteLevel(@RequestParam("customerId") Integer customerId)
    {
        return customerCareConfigService.deleteLevel(customerId);
    }
}
