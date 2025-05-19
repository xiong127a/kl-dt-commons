package com.zb.kl.kldtmetadata.types.basictypes;

import org.apache.ibatis.type.Alias;

import java.io.Serializable;

@Alias("APIResponse2")
public class APIResponse<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer code;
    private Boolean success;
    private Boolean failed;
    private String message;
    private T data;
    public APIResponse() {
    }

    public APIResponse(Integer code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public static <T> APIResponse<T> success() {
        return success(null);
    }

    public static <T> APIResponse<T> success(T data) {
        return success(ResponseCode.SUCCESS.getCode(), ResponseCode.SUCCESS.getZhMsg(), data);
    }

    public static <T> APIResponse<T> success(Integer code, String msg) {
        return success(code, msg, null);
    }

    public static <T> APIResponse<T> success(Integer code, String msg, T data) {
        return new APIResponse(code, msg, data);
    }

    public static <T> APIResponse<T> failure() {
        return failure(ResponseCode.FAILED.getCode(), ResponseCode.FAILED.getZhMsg());
    }

    public static <T> APIResponse<T> failure(Integer code, String msg) {
        return failure(code, msg, null);
    }

    public static <T> APIResponse<T> failure(Integer code, String msg, T data) {
        return new APIResponse(code, msg, data);
    }

    public Integer getCode() {
        return this.code;
    }

    public void setSuccess(Boolean success) {
        this.success = success;
    }

    public void setFailed(Boolean failed) {
        this.failed = failed;
    }

    public String getMessage() {
        return this.message;
    }

    public Boolean getSuccess() {
        return this.success;
    }

    public Boolean getFailed() {
        return this.failed;
    }

    public T getData() {
        return this.data;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setData(T data) {
        this.data = data;
    }

    public String toString() {
        return "APIResponse(code=" + this.getCode() + ", msg=" + this.getMessage() + ", data=" + this.getData() + ")";
    }

}

