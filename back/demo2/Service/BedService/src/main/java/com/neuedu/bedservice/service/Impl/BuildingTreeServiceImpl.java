package com.neuedu.bedservice.service.Impl;

import com.neuedu.bedservice.dto.TreeNode;
import com.neuedu.bedservice.mapper.BedMapper;
import com.neuedu.bedservice.mapper.BuildingMapper;
import com.neuedu.bedservice.mapper.FloorMapper;
import com.neuedu.bedservice.mapper.RoomMapper;
import com.neuedu.bedservice.service.BuildingTreeService;
import com.neuedu.po.building.Bed;
import com.neuedu.po.building.Building;
import com.neuedu.po.building.Floor;
import com.neuedu.po.building.Room;
import com.neuedu.po.utils.CommonResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
@Service
@Slf4j
public class BuildingTreeServiceImpl implements BuildingTreeService {
    @Autowired
   private BuildingMapper buildingMapper;
    @Autowired
    private BedMapper bedMapper;
    @Autowired
    private FloorMapper floorMapper;
    @Autowired
    private RoomMapper roomMapper;
    @Override
    public CommonResult getAllBuildings() {
        List<Building> buildings=buildingMapper.selectAllBuildings();
        List<TreeNode> nodes = new ArrayList<>();
        for (Building building : buildings) {
            TreeNode node = new TreeNode();
            node.setId(building.getId());
            node.setName(building.getName());
            node.setType("BUILDING");
            node.setCapacity(building.getFloorCount());
            nodes.add(node);
        }
        CommonResult result=new CommonResult<>(nodes);
        return result;
    }

    @Override
    public CommonResult getFloorsByBuildingId(Integer buildingId) {
        List<Floor> floors = floorMapper.selectFloorsByBuildingId(buildingId);
        List<TreeNode> nodes = new ArrayList<>();

        for (Floor floor : floors) {
            TreeNode node = new TreeNode();
            node.setId(floor.getId());
            node.setName(floor.getFloorName());
            node.setType("FLOOR");
            nodes.add(node);
        }
        CommonResult result=new CommonResult<>(nodes);
        return result;
    }

    @Override
    public CommonResult getRoomsByFloorId(Integer floorId) {
        List<Room> rooms = roomMapper.selectRoomsByFloorId(floorId);
        List<TreeNode> nodes = new ArrayList<>();

        for (Room room : rooms) {
            TreeNode node = new TreeNode();
            node.setId(room.getId().intValue());
            node.setName(room.getRoomNumber());
            node.setType("ROOM");
            node.setRoomNumber(room.getRoomNumber());
            node.setRoomType(room.getTotalBeds());
            node.setAvailable(room.getAvailableBeds());
            nodes.add(node);
        }
        CommonResult result=new CommonResult<>(nodes);
        return result;
    }

    @Override
    public CommonResult getAvailableBedsByRoomId(Integer roomId) {
        log.info("查询房间ID: {} 的空闲床位", roomId);
        List<Bed> beds = bedMapper.selectAvailableBedsByRoomId(roomId);
        List<TreeNode> nodes = new ArrayList<>();

        for (Bed bed : beds) {
            TreeNode node = new TreeNode();
            node.setId(bed.getId());
            node.setName(bed.getBedNumber());
            node.setType("BED");
            node.setStatus(bed.getStatus());
            nodes.add(node);
        }
        log.info("查询结果: {}", beds);
        log.info("node查询结果: {}", nodes);
        CommonResult result=new CommonResult<>(nodes);
        return result;
    }
    @Override
    public CommonResult getBedsByRoomId(Integer roomId) {
        log.info("查询房间ID: {} 的空闲床位", roomId);
        List<Bed> beds = bedMapper.selectBedsByRoomId(roomId);
        List<TreeNode> nodes = new ArrayList<>();

        for (Bed bed : beds) {
            TreeNode node = new TreeNode();
            node.setId(bed.getId());
            node.setName(bed.getBedNumber());
            node.setType("BED");
            node.setStatus(bed.getStatus());
            nodes.add(node);
        }
        log.info("查询结果: {}", beds);
        log.info("node查询结果: {}", nodes);
        CommonResult result=new CommonResult<>(nodes);
        return result;
    }
}
