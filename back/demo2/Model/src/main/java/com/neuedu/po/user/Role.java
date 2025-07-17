package com.neuedu.po.user;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.io.Serializable;

@Data
public class Role implements Serializable {
    @TableField("id")
    private Integer id;
    @TableField("role_name")
    private String roleName;
}
