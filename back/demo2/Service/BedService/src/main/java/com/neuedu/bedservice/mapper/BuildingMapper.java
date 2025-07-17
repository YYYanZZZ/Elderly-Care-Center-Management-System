package com.neuedu.bedservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.neuedu.po.building.Bed;
import com.neuedu.po.building.Building;
import com.neuedu.po.building.Room;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface BuildingMapper extends BaseMapper<Building> {
    @Select("SELECT * FROM building")
    List<Building> selectAllBuildings();
}

