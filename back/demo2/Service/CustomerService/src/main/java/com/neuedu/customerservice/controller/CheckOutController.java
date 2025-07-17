package com.neuedu.customerservice.controller;

import com.neuedu.customerservice.dto.ApproveApplyDto;
import com.neuedu.customerservice.service.CheckOutApplyService;
import com.neuedu.customerservice.service.CustomerService;
import com.neuedu.po.customer.CheckOutApply;
import com.neuedu.po.customer.GoOutApply;
import com.neuedu.po.utils.CommonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping
@RestController
public class CheckOutController {
    @Autowired
    private CheckOutApplyService checkOutApplyService;
    @Autowired
    private CustomerService customerService;
    //提交退住申请
    @RequestMapping("/check-out-list")
    public CommonResult listApplies(
            @RequestParam(value = "customerId",required = false) Integer customerId,
            @RequestParam(value = "approveStatus",required = false) String approveStatus,
            @RequestParam(value = "customerName",required = false) String customerName,
            @RequestParam(value = "pageNum",defaultValue = "1") Integer pageNum,
            @RequestParam(value = "pageSize",defaultValue = "10") Integer pageSize,
            @RequestParam(value = "signal",defaultValue = "0") Integer signal) {
        return checkOutApplyService.listApplies(customerId, approveStatus, customerName, pageNum, pageSize,signal);
    }
    @RequestMapping("/check-out-approve")
    public CommonResult approveGoOutApply(
            @RequestParam("id") Integer applyId,
            @RequestParam("approveStatus") String approveStatus,
            @RequestParam("approveUserId") String approveUserId,
            @RequestParam(value = "remark", required = false) String remark) {
        return checkOutApplyService.approveCheckOutApply(applyId, approveStatus, approveUserId, remark);
    }
    //退住确认
    @RequestMapping("/check-out-confirm")
    public CommonResult confirmGoOutApply(
            @RequestParam("id") Integer applyId) {
        return checkOutApplyService.confirmCheckOutApply(applyId);
    }
    //回院
    @RequestMapping("/check-out-return")
    public CommonResult returnGoOutApply(
            @RequestParam("id") Integer applyId) {
        return checkOutApplyService.returnGoOutApply(applyId);
    }

    //提交退住申请
    @RequestMapping("/check-out-apply")
    public CommonResult addGoOutApply(@RequestBody CheckOutApply checkOutApply)
    {
        return checkOutApplyService.addCheckOutApply(checkOutApply);
    }

}
