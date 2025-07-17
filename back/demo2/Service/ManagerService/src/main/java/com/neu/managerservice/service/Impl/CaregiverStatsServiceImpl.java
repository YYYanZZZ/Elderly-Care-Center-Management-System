package com.neu.managerservice.service.Impl;

import com.neu.managerservice.Feign.CareFeignClient;
import com.neu.managerservice.Feign.CustomerFeignClient;
import com.neu.managerservice.Feign.UserFeignClient;
import com.neu.managerservice.service.CaregiverStatsService;
import com.neuedu.po.Dto.CaregiverScheduleDTO;
import com.neuedu.po.Dto.CaregiverStatsDTO;
import com.neuedu.po.Dto.CustomerScheduleDTO;
import com.neuedu.po.Dto.ProjectScheduleDTO;
import com.neuedu.po.care.CareProject;
import com.neuedu.po.care.ClientProjectDetail;
import com.neuedu.po.care.NurseRecord;
import com.neuedu.po.customer.Customer;
import com.neuedu.po.user.User;
import com.neuedu.po.utils.CommonResult;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CaregiverStatsServiceImpl implements CaregiverStatsService {
    @Autowired
    private UserFeignClient userFeignClient;

    @Autowired
    private CustomerFeignClient customerFeignClient;

    @Autowired
    private CareFeignClient careFeignClient;
    @Override
    public List<CaregiverStatsDTO> getCaregiverStats(Integer signal) {
        String token = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes())
                .getRequest().getHeader("token");
        // 1. 找出所有护工
        List<User> caregivers = userFeignClient.getCaregivers(token);

        // 2. 每个护工都找出客户
        List<CaregiverStatsDTO> statsList = caregivers.stream()
                .map(caregiver -> {
                    CaregiverStatsDTO stats = new CaregiverStatsDTO();
                    stats.setCaregiverId(caregiver.getId());
                    stats.setCaregiverName(caregiver.getRealName());

                    // 找客户
                    List<Customer> customers = customerFeignClient.getCustomersByCaregiverId(caregiver.getId(),token);
                    stats.setCustomerCount(customers.size());

                    // 得到客户ID
                    List<Integer> customerIds = customers.stream()
                            .map(Customer::getId)
                            .collect(Collectors.toList());

                    //找客户项目
                    List<ClientProjectDetail> projects = careFeignClient.getProjectsByCustomerIds(customerIds,token);
                    stats.setTotalProjects(projects.size());

                    return stats;
                })
                .collect(Collectors.toList());
        if(signal==1){
            // 降序排序（按 totalProjects 从大到小）
            statsList.sort(Comparator.comparing(CaregiverStatsDTO::getTotalProjects).reversed());
        }
        else{
            // 3. 升序排序
            statsList.sort(Comparator.comparing(CaregiverStatsDTO::getTotalProjects));
        }
        return statsList;
    }



}
