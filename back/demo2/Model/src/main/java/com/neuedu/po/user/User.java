package com.neuedu.po.user;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class User implements Serializable {
    @TableId(value="id",type= IdType.AUTO)
    private Integer id;
    @TableField("username")
    private String username;
    @TableField("password")
    private String password;
    @TableField("real_name")
    private String realName;
    @TableField("phone")
    private String phone;
    @TableField("role_id")
    private Integer roleId;
    @TableField("create_time")
    private LocalDateTime createTime;
    @TableField(exist = false)
    private String token;
}
