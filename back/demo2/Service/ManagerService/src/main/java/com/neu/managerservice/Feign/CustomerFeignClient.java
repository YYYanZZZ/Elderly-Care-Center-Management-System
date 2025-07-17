package com.neu.managerservice.Feign;

import com.neuedu.po.customer.Customer;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "gateway",path= "/customerservice")
public interface CustomerFeignClient {
    @RequestMapping("/by-caregiver")
    List<Customer> getCustomersByCaregiverId(@RequestParam("caregiverId") Integer caregiverId,
                                             @RequestHeader("token") String token);
} 