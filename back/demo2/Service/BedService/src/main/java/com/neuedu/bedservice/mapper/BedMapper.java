package com.neuedu.bedservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.neuedu.po.building.Bed;
import com.neuedu.po.building.BedVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.springframework.data.repository.query.Param;

import java.util.List;

@Mapper
public interface BedMapper extends BaseMapper<Bed> {

        @Select("SELECT b.*, r.room_number, r.total_beds, " +
                "bu.name as building_name, bu.floor_count " +
                "FROM bed b " +
                "LEFT JOIN room r ON b.room_id = r.id " +
                "LEFT JOIN building bu ON r.building_id = bu.id " +
                "WHERE b.id = #{bedId}")
        BedVO selectBedWithDetails(@Param("bedId") Integer bedId);
        @Select("SELECT * FROM bed WHERE room_id = #{roomId} AND status =0")
        List<Bed> selectAvailableBedsByRoomId(@Param("roomId") Integer roomId);

        @Select("SELECT * FROM bed WHERE room_id = #{roomId}")
        List<Bed> selectBedsByRoomId(@Param("roomId") Integer roomId);

    }
