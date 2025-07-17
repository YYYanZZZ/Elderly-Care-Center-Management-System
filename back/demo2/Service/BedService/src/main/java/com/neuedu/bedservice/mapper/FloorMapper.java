package com.neuedu.bedservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.neuedu.po.building.Floor;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface FloorMapper extends BaseMapper<Floor> {
    @Select("SELECT * FROM floor WHERE building_id = #{buildingId}")
    List<Floor> selectFloorsByBuildingId(Integer buildingId);
}
