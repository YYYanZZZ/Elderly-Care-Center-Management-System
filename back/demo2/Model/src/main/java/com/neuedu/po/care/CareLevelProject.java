package com.neuedu.po.care;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.Value;

import java.io.Serializable;
import java.time.LocalDateTime;

@TableName("level_project")
@Data
public class CareLevelProject implements Serializable {
    @TableId(value = "id",type = IdType.AUTO)
    private Integer id;
    @TableField(value = "project_id")
    private Integer projectId;
    @TableField(value="level_id")
    private Integer levelId;
    @TableField(value = "create_time")
    private LocalDateTime createTime;
}
