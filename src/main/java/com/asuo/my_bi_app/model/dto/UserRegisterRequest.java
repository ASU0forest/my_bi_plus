package com.asuo.my_bi_app.model.dto; // 这里直接是 dto，没有 user 子包

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 用户注册请求参数
 */
@Data
public class UserRegisterRequest implements Serializable {



    /**
     * 账号
     */
    private String userAccount;

    /**
     * 密码
     */
    private String userPassword;

    /**
     * 确认密码
     */
    private String checkPassword;

    @Serial
    private static final long serialVersionUID = 1L;
}