package com.zb.kl.kldtskeleton.digital_system.definition;

/**
 * @author: guo hao
 * @date: 2024/1/31 17:53
 * @description: digital system adapter requester
 */
public interface DigitalSystemAdapterRequester {

    /**
     * 获取需要的适配器类型
     * @return
     */
    Class<? extends DigitalSystemAdapter> getNeedAdapterClazz();

}
