package com.neu.managerservice.Feign;

import com.neuedu.po.user.User;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@FeignClient(name = "gateway",path= "/userservice")
public interface UserFeignClient {
    @RequestMapping("/caregivers")
    List<User> getCaregivers(@RequestHeader("token") String token);
} 