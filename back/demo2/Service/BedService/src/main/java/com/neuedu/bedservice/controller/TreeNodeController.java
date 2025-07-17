package com.neuedu.bedservice.controller;

import com.neuedu.bedservice.dto.TreeNode;
import com.neuedu.bedservice.service.BuildingTreeService;
import com.neuedu.po.utils.CommonResult;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/TreeNode")
public class TreeNodeController {

    @Autowired
    private BuildingTreeService buildingTreeService;

    /**
     * 获取所有楼栋
     */
    @RequestMapping ("/buildings")
    public CommonResult getAllBuildings() {
        return buildingTreeService.getAllBuildings();
    }

    /**
     * 根据楼栋ID获取楼层
     */
    @RequestMapping("/floors/{buildingId}")
    public CommonResult getFloorsByBuildingId(@PathVariable(value = "buildingId") Integer buildingId) {
        return buildingTreeService.getFloorsByBuildingId(buildingId);
    }

    /**
     * 根据楼层ID获取房间
     */
    @RequestMapping("/rooms/{floorId}")
    public CommonResult getRoomsByFloorId(@PathVariable(value = "floorId") Integer floorId) {
        return buildingTreeService.getRoomsByFloorId(floorId);
    }

    /**
     * 根据房间ID获取空闲床位
     */
    @RequestMapping("/beds/{roomId}")
    public CommonResult getAvailableBedsByRoomId(@PathVariable(value ="roomId") Integer roomId) {
        return buildingTreeService.getAvailableBedsByRoomId(roomId);
    }
    @RequestMapping("/beds-/{roomId}")
    public CommonResult getBedsByRoomId(@PathVariable(value ="roomId") Integer roomId) {
        return buildingTreeService.getBedsByRoomId(roomId);
    }
}
