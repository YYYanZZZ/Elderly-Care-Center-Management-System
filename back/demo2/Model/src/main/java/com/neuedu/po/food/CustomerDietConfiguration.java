package com.neuedu.po.food;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
@Data
@TableName("customer_diet_configuration")
public class CustomerDietConfiguration implements Serializable {
    @TableId(value = "id",type = IdType.AUTO)
    private Integer id;
    @TableField(value = "customer_id")
    private Integer customerId;
    @TableField(value = "status")
    private String status;
    @TableField(value = "remark")
    private String remark;
    @TableField(value = "cycle_id")
    private Integer cycleId;
}
