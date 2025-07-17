package com.neuedu.foodservice.Feign;

import com.neuedu.po.customer.Customer;
import com.neuedu.po.utils.CommonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(value = "gateway" ,path= "/customerservice")
public interface CustomerFeign {
    @RequestMapping("/manager-query-customers")
    CommonResult queryCustomers(@RequestParam(value = "page", defaultValue = "1") Integer page,
                                @RequestParam(value = "size", defaultValue = "10") Integer size,
                                @RequestParam(value = "customerName", required = false) String customerName,
                                @RequestHeader("token") String token,
                                @RequestParam("signal") Integer signal);

    @RequestMapping("/customers-by-caregiverId")
     CommonResult listCareGiverCustomers(@RequestParam(value = "page", defaultValue = "1") Integer page,
                                               @RequestParam(value = "size", defaultValue = "10") Integer size,
                                               @RequestParam(value = "name",required = false) String name,
                                               @RequestParam(value = "signal" ,defaultValue = "0") Integer signal,
                                         @RequestHeader("token") String token
    );

}
