package com.neuedu.po.customer;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("check_in_record")
public class CheckInRecord implements Serializable {
    @TableId(value = "id",type = IdType.AUTO)
    private Integer id;
    @TableField(value = "customer_id")
    private Integer customerId;          // 客户ID
    @TableField(value = "check_in_time")
    private LocalDateTime checkInTime;      // 入住时间
    @TableField(value = "contract_end_time")
    private LocalDateTime contractEndTime;  // 合同到期时间
    @TableField(value = "create_time")
    private LocalDateTime createTime; // 记录创建时间

}
