package com.neuedu.po.building;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

@Data
@TableName("floor")
public class Floor implements Serializable {
    @TableId(value = "id",type = IdType.AUTO)
    private  Integer id;
    @TableField(value = "building_id")
    private Integer buildingId;
    @TableField(value = "floor_name")
    private String floorName;

 }
