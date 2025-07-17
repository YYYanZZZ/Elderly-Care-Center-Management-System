package com.neuedu.po.building;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class BedVO {
    private Integer id;
    private String bedNumber;
    private String status;
    private BigDecimal price;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    
    // 关联信息
    private String roomNumber;    // 房间号
    private Integer totalBeds;      // 房间类型
    private String buildingName;  // 楼名称
    private Integer floorCount;   // 楼层数
}