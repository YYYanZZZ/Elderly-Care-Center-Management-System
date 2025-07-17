package com.neuedu.customerservice.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.neuedu.customerservice.Feign.BedFeignClient;
import com.neuedu.customerservice.dto.ApproveApplyDto;
import com.neuedu.customerservice.dto.GoOutApplyWithCustomerDto;
import com.neuedu.customerservice.interceptor.JWTInterceptor;
import com.neuedu.customerservice.mapper.CustomerMapper;
import com.neuedu.customerservice.mapper.GoOutApplyMapper;
import com.neuedu.customerservice.service.GoOutApplyServie;
import com.neuedu.po.customer.CheckOutApply;
import com.neuedu.po.customer.Customer;
import com.neuedu.po.customer.GoOutApply;
import com.neuedu.po.utils.CommonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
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
public class GoOutApplyServieImpl implements GoOutApplyServie {
    @Autowired
    private GoOutApplyMapper goOutApplyMapper;
    @Autowired
    private CustomerMapper customerMapper;
    @Autowired
    BedFeignClient bedFeignClient;

    @Override
    public CommonResult addCheckOutApply(GoOutApply goOutApply) {
        if (goOutApply == null) {
            return CommonResult.failed("传入的外出申请对象不能为null");
        }
        if(goOutApply.getId()==null)
        {
            Integer currentUserId = JWTInterceptor.getCurrentUser();
        goOutApply.setCaregiverId(currentUserId);
        goOutApply.setApplyTime(LocalDateTime.now());
        int i = goOutApplyMapper.insert(goOutApply);
        CommonResult result = new CommonResult(goOutApply);
        if (i <= 0) {
            result.setNotInserted();
        }
            return result;
        }
        else {
            goOutApply.setApplyTime(LocalDateTime.now());
            int i=goOutApplyMapper.updateById(goOutApply);
            //更改客户状态
            Customer customer=customerMapper.selectById(goOutApplyMapper.selectById(goOutApply.getId()).getCustomerId());
            customer.setStatus("在住");
            int j=customerMapper.updateById(customer);
            if (j <= 0) {
               return new CommonResult(j);
            }
            //更新记录
            CommonResult result = new CommonResult(goOutApply);
            if (i <= 0) {
               return  result;
            }
            result=bedFeignClient.setBedCustomer4(customer.getBedId(),((ServletRequestAttributes) RequestContextHolder.getRequestAttributes())
                    .getRequest().getHeader("token"));
            //TODO 修改床位

            return result;
        }
    }

//    @Override
//    public CommonResult approveCheckOutApply(Integer applyId, ApproveApplyDto request) {
//        GoOutApply goOutApply = goOutApplyMapper.selectById(applyId);
//        Integer currentUserId = JWTInterceptor.getCurrentUser();
//        goOutApply.setApproveStatus(request.getApproveStatus());
//        goOutApply.setApproveUserId(currentUserId);
//        goOutApply.setApproveTime(LocalDateTime.now());
//        goOutApply.setRemark(request.getRemark());
//        int i = goOutApplyMapper.updateById(goOutApply);
//        CommonResult result = new CommonResult(i);
//        if (i <= 0) {
//            result.setNotUpdate();
//        }
//        return result;
//    }

    @Override
    public CommonResult listApplies(Integer customerId, String approveStatus, String customerName, Integer pageNum, Integer pageSize,Integer signal) {
        List<Integer> targetCustomerIds = null;
        if (StringUtils.hasText(customerName)) {
            // 根据客户名模糊查询，获取符合条件的客户ID列表
            QueryWrapper<Customer> customerWrapper = new QueryWrapper<>();
            if (StringUtils.hasText(customerName)) {
                customerWrapper.like("name", customerName);
            }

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

        // 2. 构建外出申请查询条件
        QueryWrapper<GoOutApply> wrapper = new QueryWrapper<>();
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
        if (signal == 1) {

            wrapper.eq("caregiver_id",JWTInterceptor.getCurrentUser());
        }

        // 3. 分页查询外出申请
        Page<GoOutApply> pageParam = new Page<>(pageNum, pageSize);
        Page<GoOutApply> resultPage = goOutApplyMapper.selectPage(pageParam, wrapper);

        // 4. 获取所有客户ID
        List<Integer> customerIds = new ArrayList<>();
        for (GoOutApply goOutApply : resultPage.getRecords()) {
            customerIds.add(goOutApply.getCustomerId());
        }

        // 5. 查询客户信息
        Map<Integer, String> customerNameMap = new HashMap<>();
        if (!customerIds.isEmpty()) {
            QueryWrapper<Customer> customerWrapper = new QueryWrapper<>();
            customerWrapper.in("id", customerIds);

            List<Customer> customers = customerMapper.selectList(customerWrapper);
            for (Customer customer : customers) {
                customerNameMap.put(customer.getId(), customer.getName());
            }
        }

        // 6. 组装结果
        List<GoOutApplyWithCustomerDto> dtoList = new ArrayList<>();
        for (GoOutApply goOutApply : resultPage.getRecords()) {
            GoOutApplyWithCustomerDto dto = new GoOutApplyWithCustomerDto();
            dto.setGoOutApply(goOutApply);
            dto.setCustomerName(customerNameMap.get(goOutApply.getCustomerId()));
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
    public CommonResult approveGoOutApply(Integer applyId, String approveStatus, String approveUserId, String remark) {
        // 1. 查询外出申请记录
        GoOutApply goOutApply = goOutApplyMapper.selectById(applyId);
        if (goOutApply == null) {
            return CommonResult.failed("外出申请记录不存在");
        }

        // 2. 更新外出申请记录
        goOutApply.setApproveStatus(approveStatus);
        goOutApply.setApproveUserId(approveUserId);
        goOutApply.setApproveTime(LocalDateTime.now());
        goOutApply.setRemark(remark);

        int updateResult = goOutApplyMapper.updateById(goOutApply);
        if (updateResult <= 0) {
            return CommonResult.failed("更新外出申请记录失败");
        }

//        // 3. 如果审批通过，更新客户状态为外出
//        if ("通过".equals(approveStatus)) {
//            Customer customer = customerMapper.selectById(goOutApply.getCustomerId());
//            if (customer != null) {
//                customer.setStatus("外出");
//                customer.setUpdateTime(LocalDateTime.now());
//                int customerUpdateResult = customerMapper.updateById(customer);
//                if (customerUpdateResult <= 0) {
//                    return CommonResult.failed("更新客户状态失败");
//                }
//            }
//            // 4. TODO: 调用外部服务通知相关方
//            String token = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes())
//                    .getRequest().getHeader("token");
//            System.out.println(customer.getBedId());
//            CommonResult bedUpdateResult = bedFeignClient.setBedCustomer3(customer.getBedId(), token);
//            if (bedUpdateResult.getCode() != 200) {
//                return CommonResult.failed("床状态更新失败了");
//            }
//        }
        return CommonResult.success("审批成功");
    }

    @Override
    public CommonResult confirmGoOutApply(Integer applyId, String approveUserId, String remark) {
        GoOutApply goOutApply = goOutApplyMapper.selectById(applyId);
        if (goOutApply == null) {
            return CommonResult.failed("外出申请记录不存在");
        }
        // 2. 确认外出申请记录
        goOutApply.setIsConfirmed("确认");

        int updateResult = goOutApplyMapper.updateById(goOutApply);
        if (updateResult <= 0) {
            return CommonResult.failed("更新外出申请记录失败");
        }
        Customer customer = customerMapper.selectById(goOutApply.getCustomerId());
            if (customer != null) {
                customer.setStatus("外出");
                customer.setUpdateTime(LocalDateTime.now());
                int customerUpdateResult = customerMapper.updateById(customer);
                if (customerUpdateResult <= 0) {
                    return CommonResult.failed("更新客户状态失败");
                }
            }
            // 4. TODO: 调用外部服务通知相关方
            String token = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes())
                    .getRequest().getHeader("token");
            System.out.println(customer.getBedId());
            CommonResult bedUpdateResult = bedFeignClient.setBedCustomer3(customer.getBedId(), token);
            if (bedUpdateResult.getCode() != 200) {
                return CommonResult.failed("床状态更新失败了");
            }
        return CommonResult.success("确认成功");
    }
}
