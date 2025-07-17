package com.neuedu.userservice.service.Impl;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.neuedu.userservice.interceptor.JWTInterceptor;
import com.neuedu.userservice.interceptor.JWTUtil;
import com.neuedu.userservice.mapper.UserMapper;
import com.neuedu.po.user.User;
import com.neuedu.po.utils.CommonResult;
import com.neuedu.userservice.service.UserService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
public class UserServiceImpl implements UserService {
    @Resource
    RedisTemplate redisTemplate;
    @Autowired
    UserMapper mapper;
    @Override
    public CommonResult<User> login(String loginName, String password, Integer role) {
        System.out.println(loginName+' '+password+' '+role);
        String md5Hex = DigestUtils.md5DigestAsHex(password.getBytes());
        QueryWrapper<User> wrapper=new QueryWrapper<>();
        wrapper.eq("username",loginName);
        wrapper.eq("password",password);
        wrapper.eq("role_id",role);
        User user=mapper.selectOne(wrapper);
        CommonResult result=new CommonResult();
        if(user!=null&&loginName.equals(user.getUsername())&&role.equals(user.getRoleId())){
            HashMap<String,String> map=new HashMap<>();
            map.put("username", user.getUsername());
            map.put("userId", String.valueOf(user.getId()));
            map.put("roleId", String.valueOf(user.getRoleId()));
            String token = JWTUtil.getToken(map);
            user.setToken(token);
            result.setOK(user);
            // 使用username作为key存储token
            redisTemplate.opsForValue().set(user.getUsername(), token, 1440, TimeUnit.MINUTES);
        }
        else {
            result.setNotFound();
        }
        return result;
    }

    @Override
    public CommonResult addUser(User user) {
        if (user.getUsername() == null || user.getPassword() == null) {
            return CommonResult.failed("用户名和密码不能为空");
        }
        System.out.println("添加用户我被调用了");
        // 检查用户名是否已存在
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("username", user.getUsername());
        if (mapper.selectCount(wrapper) > 0) {
            return CommonResult.usernameExist(null);
        }
        user.setId(null);// 确保ID为null，让数据库自动生成
        int i=mapper.insert(user);
        CommonResult result = new CommonResult(user);
        if(i<=0){
            result.setNotInserted();
        }
        return result;
    }

    @Override
    public CommonResult getUsers(Integer page, Integer size, String username, String phone, String realname,Integer role) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        //查询条件
        if(StringUtils.hasText(username)){
            wrapper.like("username",username);
        }
        if(StringUtils.hasText(phone)){
            wrapper.like("phone",phone);
        }
        if(StringUtils.hasText(realname)){
            wrapper.like("real_name",realname);
        }
        if(role!=null){
            wrapper.like("role_id",role);
        }

        // 3. 分页查询
        Page<User> pageParam = new Page<>(page, size);
        Page<User> resultPage = mapper.selectPage(pageParam, wrapper);

        // 4. 构建返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("list", resultPage.getRecords());        // 当前页数据
        result.put("total", resultPage.getTotal());         // 总记录数
        result.put("pages", resultPage.getPages());         // 总页数
        result.put("current", resultPage.getCurrent());     // 当前页
        result.put("size", resultPage.getSize());           // 每页大小

        return CommonResult.success(result);
    }

    @Override
    public CommonResult validateToken(String token) {
        CommonResult result = new CommonResult();
        try {
            // 1. 验证JWT token是否有效
            DecodedJWT jwt = JWTUtil.verify(token);
            if (jwt == null) {
                result.setCode(401);
                result.setMsg("无效的token");
                return result;
            }
            // 2. 从token中获取用户信息
            String username =jwt.getClaim("username").asString();
            // 3. 检查Redis中是否存在该token
            String redisToken = (String) redisTemplate.opsForValue().get(username);
            if (redisToken == null || !redisToken.equals(token)) {
                result.setCode(401);
                result.setMsg("token已过期或无效");
                return result;
            }

            // 4. 刷新token过期时间
            redisTemplate.opsForValue().set(username, token, 1440, TimeUnit.MINUTES);

            result.setCode(200);
            result.setMsg("token有效");
            return result;
        } catch (Exception e) {
            result.setCode(401);
            result.setMsg("token验证失败");
            return result;
        }
    }

    @Override
    public CommonResult getUserinfo() {
        Integer currentUserId = JWTInterceptor.getCurrentUser();
        User user=mapper.selectById(currentUserId);
        CommonResult result = new CommonResult(user);
        return result;
    }

    @Override
    public CommonResult updateuser(User user) {

// 获取当前用户ID
        Integer currentUserId = user.getId();

        // 检查是否修改了用户名
        if (user.getUsername() != null) {
            // 查询是否有其他用户使用了该用户名
            LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(User::getUsername, user.getUsername())
                    .ne(User::getId, currentUserId); // 排除当前用户

            Long count = mapper.selectCount(wrapper);
            if (count > 0) {
                // 用户名已被其他用户使用
               return CommonResult.failed("该用户名已经存在");

            }
        }

        // 用户名不存在冲突，执行更新操作
        int i = mapper.updateById(user);
        CommonResult result = new CommonResult(i);
        if (i <= 0) {
            result.setNotUpdate();
        }
        return result;
    }

    @Override
    public CommonResult deleteUser(User user) {
        System.out.println("我呀删除了");
        int i=mapper.deleteById(user);
        CommonResult result = new CommonResult(i);
        if (i <= 0) {
            result.failed("删除失败");
        }
        return result;
    }

    @Override
    public CommonResult<String> getUserName(Integer id) {
        try {
            if (id == null) {
                return CommonResult.failed("护工ID不能为空");
            }

            QueryWrapper<User> wrapper = new QueryWrapper<>();
            wrapper.eq("id", id);
            wrapper.select("real_name"); // 只查询name字段

            User caregiver = mapper.selectOne(wrapper);
            if (caregiver == null) {
                return CommonResult.failed("未找到护工信息");
            }

            return CommonResult.success(caregiver.getRealName());
        } catch (Exception e) {
            return CommonResult.failed("获取护工名称失败: " + e.getMessage());
        }
    }

    @Override
    public List<User> getCaregivers() {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("role_id", 2);  // role_id=2 for caregivers

        // Execute query and return results
        return mapper.selectList(queryWrapper);
    }
    @Override
    public CommonResult countUsersByRoles() {
        try {
            // 统计roleID为2,3,4,5的用户数量
            List<Integer> roleIds = Arrays.asList(2, 3, 4, 5);
            Map<String, Object> result = new HashMap<>();

            for (Integer roleId : roleIds) {
                QueryWrapper<User> wrapper = new QueryWrapper<>();
                wrapper.eq("role_id", roleId);
                Long count = mapper.selectCount(wrapper);
                result.put("role_" + roleId, count);
            }

            return CommonResult.success(result);
        } catch (Exception e) {
            return CommonResult.failed("统计失败: " + e.getMessage());
        }
    }

    @Override
    public CommonResult getRecentUsers() {
        try {
            // 获取创建时间最近的5条数据
            QueryWrapper<User> wrapper = new QueryWrapper<>();
            wrapper.orderByDesc("create_time");
            wrapper.last("LIMIT 5");
            List<User> users = mapper.selectList(wrapper);

            return CommonResult.success(users);
        } catch (Exception e) {
            return CommonResult.failed("获取最近用户失败: " + e.getMessage());
        }
    }

}
