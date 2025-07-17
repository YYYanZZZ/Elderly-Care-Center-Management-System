package com.neuedu.customerservice.Feign;

import com.neuedu.po.Dto.BedDto;
import com.neuedu.po.utils.CommonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(value = "gateway" ,path= "/bedservice")
public interface BedFeignClient {
    @RequestMapping("/getbed")
    CommonResult getBedById(@RequestParam("bedId") Integer bedId,
                                           @RequestHeader("token") String token);
    @RequestMapping("/setbed") //占用
    CommonResult setBedCustomer(@RequestParam ("bedId") Integer bedId,
                                @RequestHeader("token") String token
                                );
    @RequestMapping("/setbed2") //空闲
    CommonResult setBedCustomer2(@RequestParam ("bedId") Integer bedId,
                                @RequestHeader("token") String token
    );
    @RequestMapping("/setbed3") //外出
    CommonResult setBedCustomer3(@RequestParam ("bedId") Integer bedId,
                                 @RequestHeader("token") String token
    );
    @RequestMapping("/setbed4") //外出
    CommonResult setBedCustomer4(@RequestParam ("bedId") Integer bedId,
                                 @RequestHeader("token") String token
    );
}
