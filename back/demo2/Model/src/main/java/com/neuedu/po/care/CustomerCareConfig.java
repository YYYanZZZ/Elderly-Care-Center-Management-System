package com.neuedu.po.care;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("client_nursing_config")
public class CustomerCareConfig implements Serializable {
    @TableId(value = "id",type = IdType.AUTO)
    private Integer id;
    @TableField(value = "customer_id")
    private Integer customerId;
    @TableField(value = "level_id")
    private Integer levelId;
    @TableField(value = "start_date")
    private LocalDateTime startDate;
    @TableField(value = "end_date")
    private LocalDateTime endDate;
    @TableField(value = "create_time")
    private LocalDateTime createTime;
}
