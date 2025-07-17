package com.neuedu.po.care;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
@Data
@TableName("nursing_record")
public class CareRecord implements Serializable {
    @TableId(value = "id",type = IdType.AUTO)
    private Integer recordId;
    @TableField(value = "customer_id")
    private Integer customerId;
    @TableField(value = "project_id")
    private Integer projectId;
    @TableField(value = "caregiver_id")
    private Integer caregiverId;
    @TableField(value = "record_time")
    private LocalDateTime recordTime;
    @TableField(value = "quantity")
    private Integer quantity;
    @TableField(value = "create_time")
    private LocalDateTime createTime;
    @TableField(value = "is_deleted")
    private Integer isDeleted;
}
