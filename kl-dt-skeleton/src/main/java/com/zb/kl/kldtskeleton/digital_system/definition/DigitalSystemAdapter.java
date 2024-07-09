package com.zb.kl.kldtskeleton.digital_system.definition;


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

    /**
     * 初始化
     *
     * @param connParam
     * @param abilityId
     * @param digitalTwinId
     * @param propId
     * @param digitalSystem
     */
    void init(T connParam, String abilityId, String digitalTwinId, String propId, DigitalSystem digitalSystem);

}
