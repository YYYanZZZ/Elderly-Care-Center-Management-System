package com.neuedu.bedservice.service;

import com.neuedu.bedservice.dto.TreeNode;
import com.neuedu.po.utils.CommonResult;

import java.util.List;

public interface BuildingTreeService {
    // 获取所有楼栋
    CommonResult getAllBuildings();

    // 根据楼栋ID获取楼层
    CommonResult getFloorsByBuildingId(Integer buildingId);

    // 根据楼层ID获取房间
    CommonResult getRoomsByFloorId(Integer floorId);

    // 根据房间ID获取空闲床位
    CommonResult getAvailableBedsByRoomId(Integer roomId);
    // 根据房间ID获取床位
    public CommonResult getBedsByRoomId(Integer roomId);
}
