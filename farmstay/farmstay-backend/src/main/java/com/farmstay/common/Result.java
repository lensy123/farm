package com.farmstay.common;

import com.farmstay.common.enums.ErrorCode;
import lombok.Data;

@Data
public class Result<T> {

    private int code;
    private String message;
    private T data;

    private Result() {}

    private Result(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    // ---- 成功 ----

    public static <T> Result<T> ok() {
        return new Result<>(ErrorCode.SUCCESS.getCode(), ErrorCode.SUCCESS.getMessage(), null);
    }

    public static <T> Result<T> ok(T data) {
        return new Result<>(ErrorCode.SUCCESS.getCode(), ErrorCode.SUCCESS.getMessage(), data);
    }

    // ---- 失败 ----

    public static <T> Result<T> fail(int code, String message) {
        return new Result<>(code, message, null);
    }

    public static <T> Result<T> fail(ErrorCode errorCode) {
        return new Result<>(errorCode.getCode(), errorCode.getMessage(), null);
    }

    public static <T> Result<T> fail(ErrorCode errorCode, String message) {
        return new Result<>(errorCode.getCode(), message, null);
    }

    public static <T> Result<T> fail(String message) {
        return new Result<>(ErrorCode.INTERNAL_ERROR.getCode(), message, null);
    }

    // ---- 快捷异常 ----

    public static <T> Result<T> unauthorized(String message) {
        return fail(ErrorCode.UNAUTHORIZED.getCode(), message);
    }

    public static <T> Result<T> forbidden() {
        return fail(ErrorCode.FORBIDDEN);
    }

    public static <T> Result<T> error(String message) {
        return fail(ErrorCode.INTERNAL_ERROR.getCode(), message);
    }
}
