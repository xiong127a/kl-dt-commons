package com.zb.kl.kldtcommons.digital_system.definition;


/**
 * @author: guo hao
 * @date: 2024/1/31 17:41
 * @description: digital system adapter
 */
public interface DigitalSystemAdapter<T extends ConnectionParam> {

    /**
     * 获取属性面模型名称
     * @return
     */
    String getAspectModelName();

    void init(T connParam, String digitalTwinName, String propName);

}
