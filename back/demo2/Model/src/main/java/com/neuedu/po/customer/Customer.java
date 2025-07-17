package com.neuedu.po.customer;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;


import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 客户档案实体类
 */
@Data
@TableName("customer")
public class Customer implements Serializable {

    @TableId(value = "id",type = IdType.AUTO)
    private Integer id;

    @TableField(value = "name")
    private String name;              // 姓名
    @TableField(value = "id_card")
    private String idCard;            // 身份证号
    @TableField(value = "gender")
    private String gender;            // 性别（男/女）
    @TableField(value = "age")
    private Integer age;              // 年龄
    @TableField(value = "phone")
    private String phone;             // 联系电话
    @TableField(value = "family_contact")
    private String familyContact;     // 家属联系方式
    @TableField(value = "blood_type")
    private String bloodType;         // 血型
    @TableField(value = "bed_id")
    private Integer bedId;               // 关联床位ID
    @TableField(value = "caregiver_id")
    private Integer caregiverId;         // 绑定护工ID
    @TableField(value = "is_care")
    private String isCare;           // 是否护理老人（0=自理，1=需护理）
    @TableField(value = "status")
    private String status;            // 客户状态（预登记/在住/退住/注销）
    @TableField(value = "create_time")

    private LocalDateTime createTime; // 创建时间
    @TableField(value = "updata_time")
    private LocalDateTime updateTime; // 更新时间

    @TableField(exist = false)
    private LocalDateTime checkInTime;      // 入住时间
    @TableField(exist = false)
    private LocalDateTime contractEndTime;  // 合同到期时间
    @TableField(exist = false)
    private Integer CycleId;
    @TableField(exist = false)
    private String CycleName;
    @TableField(exist = false)
    private String Remark;

}