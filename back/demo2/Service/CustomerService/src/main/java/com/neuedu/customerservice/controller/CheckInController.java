package com.neuedu.customerservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.neuedu.customerservice.dto.AddCustomersCheckInDto;
import com.neuedu.customerservice.service.CheckInRecordService;
import com.neuedu.po.customer.CheckInRecord;
import com.neuedu.po.customer.Customer;
import com.neuedu.po.utils.CommonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping
public class CheckInController {
    @Autowired
    private CheckInRecordService checkInRecordService;
    @Autowired
    private ObjectMapper objectMapper;
    //修改用户合同信息
    @RequestMapping("/update")
    public CommonResult updateCustomersDate(@RequestParam(value = "customerId") Integer customerId,
                                            @RequestParam(value = "contractEndTime") LocalDateTime contractEndTime,
                                            @RequestParam(value = "bloodType") String bloodType,
                                            @RequestParam(value = "familyContact") String familyContact,
                                            @RequestParam(value = "phone") String phone,
                                            @RequestParam(value = "name") String name){
        return checkInRecordService.updateCustomersDate(customerId,contractEndTime,bloodType,familyContact,phone,name);
    }
    //添加用户合同信息
//    @RequestMapping("/insert")
//    public CommonResult addCustomersDate(@RequestBody CheckInRecord checkInRecord){
//        return checkInRecordService.addCustomersDate(checkInRecord);
//    }
    //业务需求添加新增入住登记 关联新增客户 新增入住 调用床位服务的customerid赋值 将状态改为占用
    @Transactional
    @RequestMapping("/insert")
    public CommonResult addCustomersCheckIn(@RequestBody AddCustomersCheckInDto addCustomersCheckInDto){
        return checkInRecordService.addCustomersCheckIn(addCustomersCheckInDto);
    }

    @RequestMapping("/updateBed")
    public CommonResult updateBed(@RequestParam ("bedId") Integer bedId){
        return checkInRecordService.remote(bedId);
    }
    @RequestMapping("/delete")
    public CommonResult delete(@RequestParam("bedId") Integer bedId,
                               @RequestParam("customerId") Integer customerId)
    {
        return checkInRecordService.delete(bedId,customerId);
    }


}
