package com.neuedu.bedservice.feign;


import com.neuedu.po.utils.CommonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(value = "gateway" ,path= "/customerservice")
public interface CustomerFeign {
    @RequestMapping("/changecustomerbed")
    CommonResult changeCustomerBed(@RequestParam("customerId") Integer customerId,
                            @RequestParam("newBedId") Integer newBedId,
                            @RequestHeader("token") String token);
}
