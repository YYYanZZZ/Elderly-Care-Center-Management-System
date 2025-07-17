package com.neuedu.po.customer;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("check_out_apply")
public class CheckOutApply implements Serializable {
    @TableId(value = "id",type = IdType.AUTO)
    private Integer id;
    @TableField(value = "customer_id")
    private Integer customerId;          // 客户ID
    @TableField(value = "caregiver_id")
    private Integer caregiverId;         // 提交申请的护工ID
    @TableField(value = "out_type")
    private String outType;           // 退住类型（正常退住/死亡退住/保留床位）

    @TableField(value = "reason")
    private String reason;            // 退住原因

    @TableField(value = "apply_time")
    private LocalDateTime applyTime;  // 申请时间
    @TableField(value = "approve_status")
    private String approveStatus;     // 审核状态（待审核/通过/驳回）
    @TableField(value = "approve_user_id")
    private String approveUserId;       // 审核人ID
    @TableField(value = "approve_time")
    private LocalDateTime approveTime;// 审核时间
    @TableField(value = "remark")
    private String remark;            // 审核备注
    @TableField(value = "is_back")
    private  String isBack;
    @TableField(value = "is_confirmed")
    private String isConfirmed;
}
