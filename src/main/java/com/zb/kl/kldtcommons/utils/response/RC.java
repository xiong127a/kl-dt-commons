package com.zb.kl.kldtcommons.utils.response;

/**
 * 响应码
 *
 * @author qianyue
 * @since 2024-02-27
 */
public enum  RC {

    SUCCESS(0, "成功！"),
    FAILED(1, "失败！");

    private final Integer code;
    private final String msg;

    private RC(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public Integer getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}
