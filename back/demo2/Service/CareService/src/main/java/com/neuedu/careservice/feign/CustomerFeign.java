package com.neuedu.careservice.feign;


import com.neuedu.po.Dto.CustomerQueryDto;
import com.neuedu.po.customer.Customer;
import com.neuedu.po.utils.CommonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(value = "gateway" ,path= "/customerservice")
public interface CustomerFeign {
    @RequestMapping("/query-by-name")
    CommonResult<List<CustomerQueryDto>> queryCustomersByName(@RequestParam("name") String name,
                                                              @RequestParam("signal") Integer signal,
                                                              @RequestHeader("token") String token);

    @RequestMapping("/get-name")
    CommonResult<String> getCustomerName(@RequestParam("id") Integer id,
                                         @RequestHeader("token") String token);
    @RequestMapping("/query-All")
    CommonResult<List<CustomerQueryDto>> queryAllCustomers(@RequestParam("signal") Integer signal,
                                                           @RequestHeader("token") String token);

    @RequestMapping("/by-caregiver")
    List<Customer> getCustomersByCaregiverId(@RequestParam("caregiverId") Integer caregiverId, @RequestHeader("token") String token);
}
