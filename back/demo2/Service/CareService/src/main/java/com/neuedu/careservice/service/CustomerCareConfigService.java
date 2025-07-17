package com.neuedu.careservice.service;

import com.neuedu.po.Dto.CustomerCareConfigDto;
import com.neuedu.po.care.ClientAdditionProject;
import com.neuedu.po.utils.CommonResult;

public interface CustomerCareConfigService {
    CommonResult listCustomerConfigs(Integer page, Integer size, String name,Integer signal);
    CommonResult updateOrSaveCustomerConfig(CustomerCareConfigDto configDto);

    CommonResult addClientAdditionProject(ClientAdditionProject clientAdditionProject);

    CommonResult listAdditionalProject(Integer customerId, Integer page, Integer size);

    CommonResult deleteAdditionalProject(Integer id);

    CommonResult deleteLevel(Integer customerId);
}
