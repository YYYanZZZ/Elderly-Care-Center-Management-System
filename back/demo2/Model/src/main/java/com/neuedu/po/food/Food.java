package com.neuedu.po.food;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
@Data
@TableName("food")
public class Food implements Serializable {
    @TableId(value = "id",type = IdType.AUTO)
    private Integer id;
    @TableField(value = "food_name")
    private String foodName;
    @TableField(value = "ingredients")
    private String ingredients;
    @TableField(value = "status")
    private String status;
    @TableField(value = "adjustment_remark")
    private String adjustmentRemark;
    @TableField(value = "care_need_remark")
    private String careNeedRemark;
}
