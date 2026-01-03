package com.asuo.my_bi_app.model.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 用户登录请求体
 * 前端传来的 JSON 长这样： { "userAccount": "xxx", "userPassword": "xxx" }
 */
@Data
public class UserLoginRequest implements Serializable {



    /**
     * 账号
     */
    private String userAccount;

    /**
     * 密码
     */
    private String userPassword;

    @Serial
    private static final long serialVersionUID = 1L;
}