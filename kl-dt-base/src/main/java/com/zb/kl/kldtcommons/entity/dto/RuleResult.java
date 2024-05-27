package com.zb.kl.kldtcommons.entity.dto;



/**
 * 规则执行结果类
 * @description: 结果类 @data 注解不能使用,需要手动生成get、set方法
 **/
public class RuleResult {

    private String code;
    private Object data;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }
}
