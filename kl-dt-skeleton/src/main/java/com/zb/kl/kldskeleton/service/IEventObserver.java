package com.zb.kl.kldskeleton.service;

import com.zb.kl.kldmetadata.metadata.SubscriptionDefinition;
import com.zb.kl.kldskeleton.entity.DtEvent;

import java.util.Map;

/**
 * @date 2024/4/18 16:12
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
public interface IEventObserver {
    /**
     * 处理事件
     *
     * @param dtEvent
     * @throws Exception
     */
    void processEvent(DtEvent dtEvent) throws Exception;

    /**
     * 获取订阅列表信息
     *
     * @return
     */
    Map<String, SubscriptionDefinition> getSubscriptionDefinitions();
}
