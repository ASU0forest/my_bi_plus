package com.asuo.my_bi_app.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 用户表
 * @TableName user
 */
@TableName(value = "user")
@Data
public class User implements Serializable {

    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 账号
     * 对应数据库: user_account
     */
    private String userAccount;

    /**
     * 密码
     * 对应数据库: user_password
     */
    private String userPassword;

    /**
     * 用户昵称
     * 对应数据库: username
     */
    private String username;

    /**
     * 用户头像
     * 对应数据库: user_avatar
     */
    private String userAvatar;

    /**
     * 用户角色：user/admin
     * 对应数据库: user_role
     */
    private String userRole;

    /**
     * 创建时间
     * 对应数据库: create_time
     * 自动填充：插入时填充
     */
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    /**
     * 更新时间
     * 对应数据库: update_time
     * 自动填充：插入和更新时填充
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    /**
     * 是否删除
     * 对应数据库: is_delete
     * 逻辑删除注解
     */
    @TableLogic
    private Integer isDelete;

    @Serial
    private static final long serialVersionUID = 1L;
}