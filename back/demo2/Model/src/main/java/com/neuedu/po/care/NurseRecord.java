package com.neuedu.po.care;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("care_record")
public class NurseRecord {
    @TableId(value = "id",type = IdType.AUTO)
    private  Integer id;
    @TableField(value = "caregiver_id")
    private Integer caregiverId;
    @TableField(value = "record_time")
    private String recordTime;
    @TableField(value = "care_start_time")
    private LocalDateTime careStartTime;
    @TableField(value = "care_end_time")
    private LocalDateTime careEndTime;
    @TableField(value = "detail_id")
    private Integer detailId;
    @TableField(value = "quantity")
    private Integer quantity;
    @TableField(value = "customer_id")
    private Integer customerId;
    @TableField(value = "mark")
    private  String mark;
    @TableField(value = "is_deleted")
    private  Integer isDeleted;

}
