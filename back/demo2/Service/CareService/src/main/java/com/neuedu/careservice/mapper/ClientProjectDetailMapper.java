package com.neuedu.careservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.neuedu.po.care.ClientProjectDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface ClientProjectDetailMapper extends BaseMapper<ClientProjectDetail> {

}
