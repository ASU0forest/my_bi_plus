package com.asuo.my_bi_app.common;

import lombok.Getter;

/**
 * 自定义业务异常类
 * 作用：在业务逻辑中抛出，支持错误码
 */
@Getter // 自动生成 getCode() 方法
public class BusinessException extends RuntimeException {

    /**
     * 错误码
     */
    private final int code;

    /**
     * 构造函数 1: 传入错误码和错误信息
     */
    public BusinessException(int code, String message) {
        // 把 message 传给父类 RuntimeException
        super(message);
        this.code = code;
    }

    /**
     * 构造函数 2: 传入错误码和异常对象
     */
    public BusinessException(int code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }
}