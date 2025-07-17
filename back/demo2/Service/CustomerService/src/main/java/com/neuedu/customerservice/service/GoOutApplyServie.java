package com.neuedu.customerservice.service;

import com.neuedu.customerservice.dto.ApproveApplyDto;
import com.neuedu.po.customer.GoOutApply;
import com.neuedu.po.utils.CommonResult;

public interface GoOutApplyServie {
    CommonResult addCheckOutApply(GoOutApply goOutApply);

//    CommonResult approveCheckOutApply(Integer applyId, ApproveApplyDto request);

    CommonResult listApplies(Integer customerId, String approveStatus, String customerName, Integer pageNum, Integer pageSize,Integer signal);

    CommonResult approveGoOutApply(Integer applyId, String approveStatus, String approveUserId, String remark);

    CommonResult confirmGoOutApply(Integer applyId, String approveUserId, String remark);
}
