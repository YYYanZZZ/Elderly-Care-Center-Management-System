package com.neuedu.po.food;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("diet_cycle")
public class dietCycle implements Serializable {
    @TableId(value = "id",type = IdType.AUTO)
    private Integer id;
    @TableField(value = "cycle_name")
    private String cycleName;
    @TableField(value = "cycle_type")
    private String cycleType;
    @TableField(value = "start_date")
    private LocalDateTime startDate;
    @TableField(value = "end_date")
    private LocalDateTime endDate;
    @TableField(value = "status")
    private String status;
    @TableField(value = "create_time")
    private LocalDateTime createTime;
    @TableField(value = "update_time")
    private LocalDateTime updateTime;

}
