package com.neuedu.po.building;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("room")
public class Room implements Serializable {
    @TableId(value = "id",type = IdType.AUTO)
    private Integer id;
    @TableField(value = "room_number")
    private String roomNumber;
    @TableField(value = "room_type")
    private Integer roomType;
    @TableField(value = "total_beds")
    private Integer totalBeds;
    @TableField(value = "available_beds")
    private Integer availableBeds;
    @TableField(value = "create_time")
    private LocalDateTime createTime;
    @TableField(value ="floor")
    private Integer floor;


}
