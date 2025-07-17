package com.neuedu.userservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.neuedu.po.user.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
