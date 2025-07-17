package com.neuedu.customerservice.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.neuedu.customerservice.Feign.BedFeignClient;
import com.neuedu.customerservice.dto.AddCustomersCheckInDto;
import com.neuedu.customerservice.mapper.CheckInRecordMapper;
import com.neuedu.customerservice.mapper.CustomerMapper;
import com.neuedu.customerservice.service.CheckInRecordService;
import com.neuedu.customerservice.service.CustomerService;
import com.neuedu.po.Dto.BedDto;
import com.neuedu.po.customer.CheckInRecord;
import com.neuedu.po.customer.CheckOutApply;
import com.neuedu.po.customer.Customer;
import com.neuedu.po.utils.CommonResult;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;

@Service
public class CheckInRecordServiceImpl implements CheckInRecordService {
    @Autowired
    CheckInRecordMapper checkInRecordMapper;
    @Autowired
    CustomerMapper customerMapper;
    @Autowired
    CustomerService customerService;
    @Autowired
    ObjectMapper objectMapper;
    @Autowired
    BedFeignClient bedFeignClient;
    @Override
    public CommonResult updateCustomersDate(Integer customerId, LocalDateTime contractEndTime,String bloodType,String familyContact,String phone,String name) {
        // 1. 验证客户是否存在
        Customer customer = customerMapper.selectById(customerId);
        if (customer == null) {
            return CommonResult.failed("客户不存在");
        }

        // 2. 查找客户的入住记录
        QueryWrapper<CheckInRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("customer_id", customerId);
        CheckInRecord record = checkInRecordMapper.selectOne(wrapper);

        if (record == null) {
            return CommonResult.failed("未找到客户的入住记录");
        }

        // 3. 验证新的到期时间是否合理
        if (contractEndTime.isBefore(record.getCheckInTime())) {
            return CommonResult.failed("合同到期时间不能早于入住时间");
        }

        // 4. 更新合同到期时间
        record.setContractEndTime(contractEndTime);
        int result = checkInRecordMapper.updateById(record);

        customer.setBloodType(bloodType);
        customer.setFamilyContact(familyContact);
        customer.setPhone(phone);
        customer.setName(name);
        int i= customerMapper.updateById(customer);

        if (result > 0) {
            return CommonResult.success("合同到期时间更新成功");
        } else {
            return CommonResult.failed("合同到期时间更新失败");
        }
    }

    @Override
    public CommonResult addCustomersDate(CheckInRecord checkInRecord) {
        checkInRecord.setId(null);
        checkInRecord.setCreateTime(LocalDateTime.now());
        if (checkInRecord.getCustomerId() == null) {
            return CommonResult.failed("customer_id 不能为空");
        }
        int i=checkInRecordMapper.insert(checkInRecord);
        CommonResult result = new CommonResult(checkInRecord);
        if(i<=0)
        {
            result.setNotInserted();
        }
        return result;
    }
    //业务需求添加新增入住登记 关联新增客户 新增入住 调用床位服务的customerid赋值 将状态改为占用 修改房间可用数
    @Override
    @Transactional
    public CommonResult addCustomersCheckIn(AddCustomersCheckInDto addCustomersCheckInDto) {
        // 2. 添加客户
        Customer customer = new Customer();
        BeanUtils.copyProperties(addCustomersCheckInDto, customer);
        customer.setCreateTime(LocalDateTime.now());
        customer.setStatus("在住");
        customer.setIsCare("否");

        CommonResult customerResult = customerService.addCustomer(customer);
        if (customerResult.getCode() != 200) {
            return customerResult.failed("用户添加失败");
        }

        // 4. 添加入住记录
        Customer savedCustomer = objectMapper.convertValue(customerResult.getResult(), Customer.class);
        CheckInRecord checkInRecord = new CheckInRecord();
        checkInRecord.setId(null);
        checkInRecord.setCheckInTime(addCustomersCheckInDto.getCheckInTime());
        checkInRecord.setContractEndTime(addCustomersCheckInDto.getContractEndTime());
        checkInRecord.setCustomerId(savedCustomer.getId());
        checkInRecord.setCreateTime(LocalDateTime.now());

        int insertResult = checkInRecordMapper.insert(checkInRecord);
        return new CommonResult(addCustomersCheckInDto);

    }

    @Override
    public CommonResult remote(Integer id) {
        String token = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes())
                .getRequest().getHeader("token");
        CommonResult bedUpdateResult = bedFeignClient.setBedCustomer(id, token);
        if (bedUpdateResult.getCode() != 200) {
             return CommonResult.failed("状态更新失败了");
         }
        return bedUpdateResult;
    }

    @Override
    @Transactional
    public CommonResult delete(Integer bedId, Integer customerId) {
        String token = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes())
                .getRequest().getHeader("token");
        CommonResult bedUpdateResult = bedFeignClient.setBedCustomer2(bedId, token);
        if (bedUpdateResult.getCode() != 200) {
            return CommonResult.failed("床状态更新失败了");
        }
        QueryWrapper<CheckInRecord> checkInWrapper = new QueryWrapper<>();
        checkInWrapper.eq("customer_id", customerId); // 设置查询条件：客户 ID 匹配
        CheckInRecord checkInRecord = checkInRecordMapper.selectOne(checkInWrapper);
        if (checkInRecord == null) {
            return CommonResult.failed("未找到该客户对应的入住记录");
        }

        // 4. 删除 checkInRecord 表记录（假设主键是 id，用查到的记录主键删除）
        int i = checkInRecordMapper.deleteById(checkInRecord.getId());
        if (i <= 0) {
            return CommonResult.failed("记录状态更新失败了");
        }
        int j=customerMapper.deleteById(customerId);
        if (j<=0) {
            return CommonResult.failed("用户状态更新失败了");
        }
        return  new CommonResult(j);

    }
}
