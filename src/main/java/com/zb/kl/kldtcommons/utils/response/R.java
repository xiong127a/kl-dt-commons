package com.zb.kl.kldtcommons.utils.response;

/**
 * 响应
 *
 * @author qianyue
 * @since 2024-02-27
 */
public class R<T> {
    private Integer code;
    private String msg;
    private T data;

    public R() {
    }

    public R(Integer code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    public static <T> R<T> success() {
        return success(null);
    }

    public static <T> R<T> success(T data) {
        return success(RC.SUCCESS.getCode(), RC.SUCCESS.getMsg(), data);
    }

    public static <T> R<T> success(Integer code, String msg) {
        return success(code, msg, null);
    }

    public static <T> R<T> success(Integer code, String msg, T data) {
        return new R(code, msg, data);
    }

    public static <T> R<T> failure() {
        return failure(RC.FAILED.getCode(), RC.FAILED.getMsg());
    }

    public static <T> R<T> failure(Integer code, String msg) {
        return failure(code, msg, null);
    }

    public static <T> R<T> failure(Integer code, String msg, T data) {
        return new R(code, msg, data);
    }

    public Integer getCode() {
        return this.code;
    }

    public String getMsg() {
        return this.msg;
    }

    public T getData() {
        return this.data;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public void setData(T data) {
        this.data = data;
    }

    @Override
    public String toString() {
        return "R{" +
                "code=" + code +
                ", msg='" + msg + '\'' +
                ", data=" + data +
                '}';
    }
}
