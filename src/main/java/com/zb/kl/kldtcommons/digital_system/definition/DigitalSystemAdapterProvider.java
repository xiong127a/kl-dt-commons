package com.zb.kl.kldtcommons.digital_system.definition;

import java.util.List;
import java.util.Map;

/**
 * @author: guo hao
 * @date: 2024/1/31 17:42
 * @description: digital system adapter provider
 */
public interface DigitalSystemAdapterProvider {

    /**
     * 获取所有适配器类型
     * @return
     */
    Map<String, DigitalSystemAdapter> listAllAdapter();

    /**
     * 添加适配器类型
     * @param abilityId
     * @param digitalTwinId
     * @param propertyId
     * @param adapterClazz
     * @param adapter
     */
    void addAdapter(String abilityId, String digitalTwinId, String propertyId, Class<? extends DigitalSystemAdapter> adapterClazz, DigitalSystemAdapter adapter);

    /**
     * 判断是否支持指定适配器类型
     * @param adapterClazz
     * @return
     */
    boolean isSupportAdapter(Class<? extends DigitalSystemAdapter> adapterClazz);

    /**
     * 获取指定适配器
     * @param adapterClazz
     * @param abilityId
     * @param digitalTwinId
     * @param propertyId
     * @param digitalSystem
     * @return
     * @throws Exception
     */
    DigitalSystemAdapter getAdapterInstance(Class<? extends DigitalSystemAdapter> adapterClazz, String abilityId, String digitalTwinId, String propertyId,DigitalSystem digitalSystem) throws Exception;

}
