package com.neuedu.customerservice.service;

import com.neuedu.customerservice.dto.ApproveApplyDto;
import com.neuedu.po.customer.CheckOutApply;
import com.neuedu.po.utils.CommonResult;

public interface CheckOutApplyService {

    CommonResult listApplies(Integer customerId, String approveStatus, String customerName, Integer pageNum, Integer pageSize,Integer signal);

    CommonResult approveCheckOutApply(Integer applyId, String approveStatus, String approveUserId, String remark);

    CommonResult addCheckOutApply(CheckOutApply checkOutApply);

    CommonResult confirmCheckOutApply(Integer applyId);

    CommonResult returnGoOutApply(Integer applyId);
}
