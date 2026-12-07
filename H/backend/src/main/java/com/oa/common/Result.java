package com.oa.common;

import lombok.Data;

/**
 * 统一响应结果封装
 *
 * @param <T> 数据类型
 */
@Data
public class Result<T> {

    /** 状态码：0成功 401未认证 403无权限 500失败 */
    private int code;
    /** 提示信息 */
    private String message;
    /** 响应数据 */
    private T data;

    public static <T> Result<T> success() {
        return build(0, "操作成功", null);
    }

    public static <T> Result<T> success(T data) {
        return build(0, "操作成功", data);
    }

    public static <T> Result<T> success(String message, T data) {
        return build(0, message, data);
    }

    public static <T> Result<T> error(String message) {
        return build(500, message, null);
    }

    public static <T> Result<T> error(int code, String message) {
        return build(code, message, null);
    }

    private static <T> Result<T> build(int code, String message, T data) {
        Result<T> r = new Result<>();
        r.setCode(code);
        r.setMessage(message);
        r.setData(data);
        return r;
    }
}
