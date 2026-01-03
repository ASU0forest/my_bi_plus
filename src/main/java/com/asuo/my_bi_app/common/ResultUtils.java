package com.asuo.my_bi_app.common;

public class ResultUtils {
    public static <T> BaseResponse<T> success( T data){
        return new BaseResponse<>(200, data, "OK");
    }

    public static <T> BaseResponse<T> error(Integer code, String message){
        return new BaseResponse<>(code, null, message);
    }
}
