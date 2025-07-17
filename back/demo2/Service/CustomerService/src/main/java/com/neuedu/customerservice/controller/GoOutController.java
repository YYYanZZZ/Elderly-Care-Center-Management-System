package com.neuedu.customerservice.controller;

import com.neuedu.customerservice.dto.ApproveApplyDto;
import com.neuedu.customerservice.service.GoOutApplyServie;
import com.neuedu.po.customer.GoOutApply;
import com.neuedu.po.utils.CommonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping
public class GoOutController {
    @Autowired
    private GoOutApplyServie goOutApplyServie;
    //提交外出申请
    @RequestMapping("/go-out-apply")
    public CommonResult addGoOutApply(@RequestBody GoOutApply goOutApply)
    {
        return goOutApplyServie.addCheckOutApply(goOutApply);
    }
    //审核外出申请
//    @RequestMapping("/goout/approve")
//    public CommonResult approveCheckOutApply(@RequestParam(value = "Id") Integer applyId,
//                                             @RequestBody ApproveApplyDto request) {
//        return goOutApplyServie.approveCheckOutApply(applyId, request);
//
//    }
    //查询外出申请列表
    @RequestMapping("/go-out-list")
    public CommonResult listApplies(
            @RequestParam(value = "customerId",required = false) Integer customerId,
            @RequestParam(value = "approveStatus",required = false) String approveStatus,
            @RequestParam(value = "customerName",required = false) String customerName,
            @RequestParam(value = "pageNum",defaultValue = "1") Integer pageNum,
            @RequestParam(value = "signal",defaultValue = "0") Integer signal,
            @RequestParam(value = "pageSize",defaultValue = "10") Integer pageSize) {
        return goOutApplyServie.listApplies(customerId, approveStatus, customerName, pageNum, pageSize,signal);
    }
    @RequestMapping("/go-out-approve")
    public CommonResult approveGoOutApply(
            @RequestParam("id") Integer applyId,
            @RequestParam("approveStatus") String approveStatus,
            @RequestParam("approveUserId") String approveUserId,
            @RequestParam(value = "remark", required = false) String remark) {
        return goOutApplyServie.approveGoOutApply(applyId, approveStatus, approveUserId, remark);
    }
    @RequestMapping("/go-out-confirm")
    public CommonResult confirmGoOutApply(
            @RequestParam("id") Integer applyId,
            @RequestParam("approveUserId") String approveUserId,
            @RequestParam(value = "remark", required = false) String remark) {
        return goOutApplyServie.confirmGoOutApply(applyId, approveUserId, remark);
    }
}
