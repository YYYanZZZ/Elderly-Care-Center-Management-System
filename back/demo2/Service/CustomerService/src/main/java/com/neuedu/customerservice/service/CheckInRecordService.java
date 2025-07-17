package com.neuedu.customerservice.service;

import com.neuedu.customerservice.dto.AddCustomersCheckInDto;
import com.neuedu.po.customer.CheckInRecord;
import com.neuedu.po.utils.CommonResult;

import java.time.LocalDateTime;

public interface CheckInRecordService {
    CommonResult updateCustomersDate(Integer customerId, LocalDateTime contractEndTime,String bloodType,String familyContact,String phone,String name);
    CommonResult addCustomersDate(CheckInRecord checkInRecord);

    CommonResult addCustomersCheckIn(AddCustomersCheckInDto addCustomersCheckInDto);

    CommonResult remote(Integer id);

    CommonResult delete(Integer bedId, Integer customerId);
}
