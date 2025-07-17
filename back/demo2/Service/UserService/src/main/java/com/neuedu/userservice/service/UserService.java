package com.neuedu.userservice.service;

import com.neuedu.po.user.User;
import com.neuedu.po.utils.CommonResult;

import java.util.List;

public interface UserService {
    CommonResult<User> login(String loginName, String password, Integer role);
    CommonResult addUser (User user);

    CommonResult getUsers(Integer page, Integer size, String username, String phone, String realname,Integer role);

    CommonResult validateToken(String token);

    CommonResult getUserinfo();

    CommonResult updateuser(User user);

    CommonResult deleteUser(User user);

    CommonResult getUserName(Integer id);

    List<User> getCaregivers();

    CommonResult countUsersByRoles();

    CommonResult getRecentUsers();
}
