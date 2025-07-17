package com.neuedu.po.care;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
@Data
@TableName("client_additional_project")
public class ClientAdditionProject implements Serializable {
    @TableId(value = "id",type = IdType.AUTO)
    private  Integer id;
    @TableField(value = "customer_id")
    private Integer customerId;
    @TableField(value = "project_id")
    private Integer projectId;
    @TableField(value = "quantity")
    private Integer quantity;
    @TableField(value = "start_date")
    private LocalDateTime startDate ;
    @TableField(value = "end_date")
    private LocalDateTime endDate;
    @TableField(value = "status")
    private String status;
    @TableField(value = "create_time")
    private LocalDateTime createTime;
}
