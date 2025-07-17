package com.neuedu.careservice.feign;

import com.neuedu.po.utils.CommonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "gateway", path = "/userservice")
public interface CaregiverFeign {
    
    @RequestMapping("/getname")
    CommonResult<String> getCaregiverName(@RequestParam("id") Integer id, @RequestHeader("token") String token);
} 