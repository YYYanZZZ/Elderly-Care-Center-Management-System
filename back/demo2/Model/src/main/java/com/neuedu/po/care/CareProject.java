package com.neuedu.po.care;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("nursing_project")
public class CareProject implements Serializable {
    @TableId(value = "id",type = IdType.AUTO)
    private Integer id;
    @TableField(value = "name")
    private String name;
    @TableField(value = "price")
    private BigDecimal price;
    @TableField(value = "execution_cycle")
    private String executionCycle;
    @TableField(value = "execution_times")
    private String executionTimes;
    @TableField(value = "status")
    private String status;
    @TableField(value = "create_time")
    private LocalDateTime createTime;
    @TableField(value = "update_time")
    private LocalDateTime updateTime;
    @TableField(value = "is_deleted")
    private  Integer isDelete;//逻辑删除 0没删除 1删除了
    // 可选字段：用于前端显示或业务扩展




}
