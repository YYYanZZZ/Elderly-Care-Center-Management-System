package com.neuedu.customerservice.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ApproveApplyDto {

    private String approveStatus;     // 审核状态（待审核/通过/驳回）
    private String remark;            // 审核备注
}
