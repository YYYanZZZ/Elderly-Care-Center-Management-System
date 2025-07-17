package com.neuedu.po.food;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
@Data
@TableName("cycle_diet_detail")
public class CycleDietDetail implements Serializable {
    @TableId(value = "id",type = IdType.AUTO)
    private  Integer id;
    @TableField(value = "cycle_id")
    private Integer cycleId;
    @TableField(value = "week_day")
    private String weekDay;
    @TableField(value = "category")
    private String category;
    @TableField(value = "food_id")
    private Integer foodId;
    @TableField(value = "status")
    private String status;
    @TableField(value = "remark")
    private String remark;
}
