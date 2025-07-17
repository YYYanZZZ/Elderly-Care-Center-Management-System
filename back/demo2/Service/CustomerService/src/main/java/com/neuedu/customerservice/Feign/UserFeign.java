package com.neuedu.customerservice.Feign;

import com.neuedu.po.utils.CommonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(value = "gateway" ,path= "/userservice")
public interface UserFeign {

    @RequestMapping("/getname")
    CommonResult getUserRealName(@RequestParam("id") Integer id,
                                 @RequestHeader("token") String token);
}
