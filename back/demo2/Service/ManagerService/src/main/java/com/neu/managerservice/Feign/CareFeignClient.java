package com.neu.managerservice.Feign;

import com.neuedu.po.care.ClientProjectDetail;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "gateway",path= "/careservice")
public interface CareFeignClient {
    @RequestMapping("/by-customer-ids")
    List<ClientProjectDetail> getProjectsByCustomerIds(@RequestParam("customerIds") List<Integer> customerIds,
                                                       @RequestHeader("token") String token);
} 