package com.neuedu.customerservice.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.neuedu.customerservice.Feign.BedFeignClient;
import com.neuedu.customerservice.dto.ApproveApplyDto;
import com.neuedu.customerservice.dto.CheckOutApplyWithCustomerDto;
import com.neuedu.customerservice.dto.GoOutApplyWithCustomerDto;
import com.neuedu.customerservice.mapper.CheckOutApplyMapper;
import com.neuedu.customerservice.mapper.CustomerMapper;
import com.neuedu.customerservice.service.CheckOutApplyService;
import com.neuedu.po.customer.CheckOutApply;
import com.neuedu.po.customer.Customer;
import com.neuedu.po.customer.GoOutApply;
import com.neuedu.po.user.User;
import com.neuedu.po.utils.CommonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.neuedu.customerservice.interceptor.JWTInterceptor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CheckOutApplyServiceImpl implements CheckOutApplyService {
    @Autowired
    private CheckOutApplyMapper checkOutApplyMapper;
    @Autowired
    private CustomerMapper customerMapper;
@Autowired
    BedFeignClient bedFeignClient;
    @Override
    public CommonResult listApplies(Integer customerId, String approveStatus, String customerName, Integer pageNum, Integer pageSize,Integer signal) {
        List<Integer> targetCustomerIds = null;
        if (StringUtils.hasText(customerName)) {
            // 根据客户名模糊查询，获取符合条件的客户ID列表
            QueryWrapper<Customer> customerWrapper = new QueryWrapper<>();
            customerWrapper.like("name", customerName);
            List<Customer> customers = customerMapper.selectList(customerWrapper);
            if (!customers.isEmpty()) {
                targetCustomerIds = customers.stream()
                        .map(Customer::getId)
                        .collect(Collectors.toList());
            } else {
                // 如果没有找到匹配的客户，直接返回空结果
                Map<String, Object> emptyResult = new HashMap<>();
                emptyResult.put("list", new ArrayList<>());
                emptyResult.put("total", 0L);
                emptyResult.put("pages", 0L);
                emptyResult.put("current", pageNum);
                emptyResult.put("size", pageSize);
                return CommonResult.success(emptyResult);
            }
        }

        // 2. 构建退房申请查询条件
        QueryWrapper<CheckOutApply> wrapper = new QueryWrapper<>();
        if (customerId != null) {
            wrapper.eq("customer_id", customerId);
        }
        if (StringUtils.hasText(approveStatus)) {
            wrapper.eq("approve_status", approveStatus);
        }
        // 如果通过客户名搜索，添加客户ID条件
        if (targetCustomerIds != null && !targetCustomerIds.isEmpty()) {
            wrapper.in("customer_id", targetCustomerIds);
        }
        if(signal==1) {

                wrapper.eq("caregiver_id", JWTInterceptor.getCurrentUser());

        }
        // 3. 分页查询外出申请
        Page<CheckOutApply> pageParam = new Page<>(pageNum, pageSize);
        Page<CheckOutApply> resultPage = checkOutApplyMapper.selectPage(pageParam, wrapper);

        // 4. 获取所有客户ID
        List<Integer> customerIds = new ArrayList<>();
        for (CheckOutApply checkOutApply : resultPage.getRecords()) {
            customerIds.add(checkOutApply.getCustomerId());
        }

        // 5. 查询客户信息
        Map<Integer, String> customerNameMap = new HashMap<>();
        Map<Integer, String> customerStatusMap = new HashMap<>();
        if (!customerIds.isEmpty()) {
            QueryWrapper<Customer> customerWrapper = new QueryWrapper<>();
            customerWrapper.in("id", customerIds);
            List<Customer> customers = customerMapper.selectList(customerWrapper);
            for (Customer customer : customers) {
                customerNameMap.put(customer.getId(), customer.getName());
                customerStatusMap.put(customer.getId(),customer.getStatus());
            }
        }

        // 6. 组装结果
        List<CheckOutApplyWithCustomerDto> dtoList = new ArrayList<>();
        for (CheckOutApply checkOutApply : resultPage.getRecords()) {
            CheckOutApplyWithCustomerDto dto = new CheckOutApplyWithCustomerDto();
            dto.setCheckOutApply(checkOutApply);
            dto.setCustomerName(customerNameMap.get(checkOutApply.getCustomerId()));
            dto.setStatus(customerStatusMap.get(checkOutApply.getCustomerId()));
            dtoList.add(dto);
        }

        // 7. 构建返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("list", dtoList);
        result.put("total", resultPage.getTotal());
        result.put("pages", resultPage.getPages());
        result.put("current", resultPage.getCurrent());
        result.put("size", resultPage.getSize());

        return CommonResult.success(result);
    }

    @Transactional
    @Override
    public CommonResult approveCheckOutApply(Integer applyId, String approveStatus, String approveUserId, String remark) {
        // 1. 查询外出申请记录
        CheckOutApply checkOutApply = checkOutApplyMapper.selectById(applyId);
        if (checkOutApply == null) {
            return CommonResult.failed("外出申请记录不存在");
        }

        // 2. 更新外出申请记录
        checkOutApply.setApproveStatus(approveStatus);
        checkOutApply.setApproveUserId(approveUserId);
        checkOutApply.setApproveTime(LocalDateTime.now());
        checkOutApply.setRemark(remark);
        int updateResult = checkOutApplyMapper.updateById(checkOutApply);
        if (updateResult <= 0) {
            return CommonResult.failed("更新外出申请记录失败");
        }

//        // 3. 如果审批通过，更新客户状态为退住
//        if ("通过".equals(approveStatus)&&!"保留床位".equals(checkOutApply.getOutType())) {
//            Customer customer = customerMapper.selectById(checkOutApply.getCustomerId());
//            // 4. TODO: 调用外部服务通知相关方
//            String token = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes())
//                    .getRequest().getHeader("token");
//            System.out.println(customer.getBedId());
//            CommonResult bedUpdateResult = bedFeignClient.setBedCustomer2(customer.getBedId(), token);
//            if (bedUpdateResult.getCode() != 200) {
//                return CommonResult.failed("床状态更新失败了");
//            }
//            if (customer != null) {
//                customer.setStatus(checkOutApply.getOutType());
//                customer.setUpdateTime(LocalDateTime.now());
//                // 创建 UpdateWrapper 来指定要更新的字段
//                UpdateWrapper<Customer> updateWrapper = new UpdateWrapper<>();
//                updateWrapper.eq("id", customer.getId())
//                        .set("bed_id", null)
//                        .set("caregiver_id", null)
//                        .set("status", customer.getStatus())
//                        .set("updata_time", customer.getUpdateTime())
//                        .set("is_care","否");
//                int customerUpdateResult = customerMapper.update(null, updateWrapper);
//                if (customerUpdateResult <= 0) {
//                    return CommonResult.failed("更新客户状态失败");
//                }
//            }
//        } else if ("通过".equals(approveStatus)&&"保留床位".equals(checkOutApply.getOutType())) {
//            Customer customer = customerMapper.selectById(checkOutApply.getCustomerId());
//            if (customer != null) {
//                customer.setStatus("暂时退住");
//                customer.setUpdateTime(LocalDateTime.now());
//                int customerUpdateResult = customerMapper.updateById(customer);
//                if (customerUpdateResult <= 0) {
//                    return CommonResult.failed("更新客户状态失败");
//                }
//            }
//        }
        return CommonResult.success("审批成功");
    }

    @Override
    public CommonResult addCheckOutApply(CheckOutApply checkOutApply) {
        if (checkOutApply == null) {
            return CommonResult.failed("传入的外出申请对象不能为null");
        }
        if(checkOutApply.getId()==null)
        {
            Integer currentUserId = JWTInterceptor.getCurrentUser();
            checkOutApply.setCaregiverId(currentUserId);
            checkOutApply.setApplyTime(LocalDateTime.now());
            int i = checkOutApplyMapper.insert(checkOutApply);
            CommonResult result = new CommonResult(checkOutApply);
            if (i <= 0) {
                result.setNotInserted();
            }
            return result;
        }
        else {
            checkOutApply.setApplyTime(LocalDateTime.now());
            int i=checkOutApplyMapper.updateById(checkOutApply);
            CommonResult result = new CommonResult(checkOutApply);
            if (i <= 0) {
                result.setNotInserted();
            }
            return result;
        }
    }

    @Override
    public CommonResult confirmCheckOutApply(Integer applyId) {
        CheckOutApply checkOutApply = checkOutApplyMapper.selectById(applyId);
        if (checkOutApply == null) {
            return CommonResult.failed("外出申请记录不存在");
        }
        checkOutApply.setIsConfirmed("确认");
        int updateResult = checkOutApplyMapper.updateById(checkOutApply);
        if (updateResult <= 0) {
            return CommonResult.failed("更新外出申请记录失败");
        }
                // 3. 如果审批通过，更新客户状态为退住
        if ("通过".equals(checkOutApply.getApproveStatus())&&!"保留床位".equals(checkOutApply.getOutType())) {
            Customer customer = customerMapper.selectById(checkOutApply.getCustomerId());
            // 4. TODO: 调用外部服务通知相关方
            String token = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes())
                    .getRequest().getHeader("token");
            System.out.println(customer.getBedId());
            CommonResult bedUpdateResult = bedFeignClient.setBedCustomer2(customer.getBedId(), token);
            if (bedUpdateResult.getCode() != 200) {
                return CommonResult.failed("床状态更新失败了");
            }
            if (customer != null) {
                customer.setStatus(checkOutApply.getOutType());
                customer.setUpdateTime(LocalDateTime.now());
                // 创建 UpdateWrapper 来指定要更新的字段
                UpdateWrapper<Customer> updateWrapper = new UpdateWrapper<>();
                updateWrapper.eq("id", customer.getId())
                        .set("bed_id", null)
                        .set("caregiver_id", null)
                        .set("status", customer.getStatus())
                        .set("updata_time", customer.getUpdateTime())
                        .set("is_care","否");
                int customerUpdateResult = customerMapper.update(null, updateWrapper);
                if (customerUpdateResult <= 0) {
                    return CommonResult.failed("更新客户状态失败");
                }
            }
        } else if ("通过".equals(checkOutApply.getApproveStatus())&&"保留床位".equals(checkOutApply.getOutType())) {
            Customer customer = customerMapper.selectById(checkOutApply.getCustomerId());
            if (customer != null) {
                customer.setStatus("暂时退住");
                customer.setUpdateTime(LocalDateTime.now());
                int customerUpdateResult = customerMapper.updateById(customer);
                if (customerUpdateResult <= 0) {
                    return CommonResult.failed("更新客户状态失败");
                }
            }
        }
        return CommonResult.success("确认成功");
    }

    @Override
    public CommonResult returnGoOutApply(Integer applyId) {
        // 1. 查询外出申请记录
        CheckOutApply checkOutApply = checkOutApplyMapper.selectById(applyId);
        if (checkOutApply == null) {
            return CommonResult.failed("外出申请记录不存在");
        }
        Customer customer = customerMapper.selectById(checkOutApply.getCustomerId());
        if (customer != null) {
            customer.setStatus("在住");
            customer.setUpdateTime(LocalDateTime.now());
            int customerUpdateResult = customerMapper.updateById(customer);
            if (customerUpdateResult <= 0) {
                return CommonResult.failed("更新客户状态失败");
            }
        }
        return CommonResult.success("回院成功");
    }
}
