package com.neuedu.userservice.controller;

import com.neuedu.po.user.User;
import com.neuedu.po.utils.CommonResult;
import com.neuedu.userservice.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping
public class UserController {
    @Autowired
    private UserService userService;
    @RequestMapping("/login")
    public CommonResult<User> login(@RequestParam(name="loginName") String loginName,
                                    @RequestParam(name="password") String password,
                                    @RequestParam(name = "role") Integer role)
    {
        return userService.login(loginName,password,role);
    }
    @RequestMapping("/adduser")
    public CommonResult addUser(@RequestBody User user)
    {
        return userService.addUser(user);
    }
    @RequestMapping("/updateuser")
    public  CommonResult updateuser(@RequestBody User user) {
        return userService.updateuser(user);
    }
    @RequestMapping("/users")
    public CommonResult ListUser(   @RequestParam(value = "page", defaultValue = "1") Integer page,
                                    @RequestParam(value = "size", defaultValue = "10") Integer size,
                                    @RequestParam(value = "username", required = false) String username,
                                    @RequestParam(value = "phone", required = false) String phone,
                                    @RequestParam(value = "realname", required = false) String realname,
                                    @RequestParam(value = "roleid",required = false) Integer role ){
        return userService.getUsers(page,size,username,phone,realname,role);
    }
    @RequestMapping("/validateToken")
    public CommonResult validateToken(@RequestParam(value = "token") String token) {
        return userService.validateToken(token);
    }
    @RequestMapping("/userinfo")
    public CommonResult getUserinfo()
    {
        return userService.getUserinfo();
    }
    @RequestMapping("/delete")
    public CommonResult deleteUser(@RequestBody User user)
    {
        return userService.deleteUser(user);
    }
    @RequestMapping("/getname")
    public CommonResult<String> getCaregiverName(@RequestParam("id") Integer id){
        return userService.getUserName(id);
    }
    @RequestMapping("/caregivers")
    List<User> getCaregivers(){
        return userService.getCaregivers();
    }
    @RequestMapping("/count-by-roles")
    public CommonResult countUsersByRoles() {
        return userService.countUsersByRoles();
    }
    @RequestMapping("/recent-users")
    public CommonResult getRecentUsers() {
        return userService.getRecentUsers();
    }

}
