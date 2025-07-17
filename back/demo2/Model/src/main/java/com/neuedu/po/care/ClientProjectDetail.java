package com.neuedu.po.care;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@TableName("client_project_detail")
@Data
public class ClientProjectDetail implements Serializable {
    
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    
    @TableField(value = "customer_id")
    private Integer customerId;
    
    @TableField(value = "project_id")
    private Integer projectId;
    
    @TableField(value = "level_id")
    private Integer levelId;
    
    @TableField(value = "quantity")
    private Integer quantity;
    
    @TableField(value = "start_date")
    private LocalDateTime startDate;
    
    @TableField(value = "end_date")
    private LocalDateTime endDate;
    @TableField(value = "is_deleted")
    private Integer isDeleted;

}