package com.neuedu.customerservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.neuedu.po.customer.GoOutApply;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface GoOutApplyMapper extends BaseMapper<GoOutApply> {
    @Select("SELECT or.* " +
            "FROM go_out_play or " +
            "JOIN customer u ON or.customer_id = u.id " +
            "WHERE u.name LIKE CONCAT('%', #{customerName}, '%')")
    List<GoOutApply> selectByCustomerName(String customerName);
}
