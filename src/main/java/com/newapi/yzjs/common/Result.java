
package com.newapi.yzjs.common;

import com.newapi.yzjs.constant.ResponseCode;
import lombok.Data;

@Data
public class Result<T> {
    private Boolean success;
    private Integer code;
    private String message;
    private T data;

    public Result() {
    }

    public Result(Integer code, String message, T data) {
        this(code == ResponseCode.SUCCESS.getCode(), code, message, data);
    }

    public Result(Boolean success, Integer code, String message, T data) {
        this.success = success;
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public static <T> Result<T> ok() {
        return ok(null);
    }

    public static <T> Result<T> ok(T data) {
        return new Result<>(true, ResponseCode.SUCCESS.getCode(), ResponseCode.SUCCESS.getMessage(), data);
    }

    public static <T> Result<T> ok(String message, T data) {
        return new Result<>(true, ResponseCode.SUCCESS.getCode(), message, data);
    }

    public static <T> Result<T> error(String message) {
        return error(ResponseCode.INTERNAL_SERVER_ERROR.getCode(), message);
    }

    public static <T> Result<T> error(Integer code, String message,T data) {
        return new Result<>(false, code, message, data);
    }

    public static <T> Result<T> error(Integer code, String message) {
        return new Result<>(false, code, message, null);
    }

    public static <T> Result<T> error(ResponseCode responseCode) {
        return new Result<>(false, responseCode.getCode(), responseCode.getMessage(), null);
    }

    public static <T> Result<T> error(ResponseCode responseCode, T data) {
        return new Result<>(false, responseCode.getCode(), responseCode.getMessage(), data);
    }

    public static <T> Result<T> error(ResponseCode responseCode, String message) {
        return new Result<>(false, responseCode.getCode(), message, null);
    }
}

