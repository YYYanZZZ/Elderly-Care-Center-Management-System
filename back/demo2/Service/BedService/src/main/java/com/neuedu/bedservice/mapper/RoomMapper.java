package com.neuedu.bedservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.neuedu.po.building.Room;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface RoomMapper extends BaseMapper<Room> {
    @Select("SELECT * FROM room WHERE floor = #{floorId} ")
    List<Room> selectRoomsByFloorId(Integer floorId);
}
