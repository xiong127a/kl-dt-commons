package com.zb.kl.kldtcommons.digital_system.definition;

import java.util.List;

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
    List<Class<? extends DigitalSystemAdapter>> listAllAdapter();

    /**
     * 添加适配器类型
     * @param adapterClazz
     */
    void addAdapter(Class<? extends DigitalSystemAdapter> adapterClazz);

    /**
     * 判断是否支持指定适配器类型
     * @param adapterClazz
     * @return
     */
    boolean isSupportAdapter(Class<? extends DigitalSystemAdapter> adapterClazz);

    /**
     * 获取指定适配器
     * @param adapterClazz
     * @return
     */
    DigitalSystemAdapter getAdapterInstance(Class<? extends DigitalSystemAdapter> adapterClazz);

}
