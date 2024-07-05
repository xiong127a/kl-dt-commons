package com.zb.kl.kldtcommons.entity.dto;

import java.util.HashMap;
import java.util.Map;

/**
 * 规则执行入参
 * @description 规则对象实例: 即drools中的fact对象
 */
public class RuleObject {

    /**
     * 参数集合
     */
    public Map<String, Object> paramMap = new HashMap<String, Object>();
    /**
     * 参数集合
     */
    public Map<String, Object> resultMap = new HashMap<String, Object>();

    public RuleObject() {

    }

    /**
     * 克隆Params
     *
     * @param paramsDate
     */
    public RuleObject(Map<String, Object> paramsDate) {
        for (Map.Entry it : paramsDate.entrySet()) {
            setParam(it.getKey().toString(), it.getValue());
        }
    }

    /**
     * 参数取值
     * 出参都是String类型，生成规则文本时通过text_rule_object中定义的数据类型进行转换
     * 取不到时返回null
     *
     * @param key
     * @return
     */
    public String params(String key) {
        if (!paramMap.containsKey(key)) {
            return null;
        } else {
            String value = String.valueOf(paramMap.get(key));
            return value == "null" ? null : value;
        }
    }

    /**
     * 参数赋值
     *
     * @param key
     * @param value
     * @return
     */
    public void setParam(String key, Object value) {
        paramMap.put(key, value);
    }

}
