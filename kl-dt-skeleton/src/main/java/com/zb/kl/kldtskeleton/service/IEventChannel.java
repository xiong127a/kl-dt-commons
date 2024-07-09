package com.zb.kl.kldtskeleton.service;

import com.zb.kl.kldtskeleton.entity.DtEvent;

import java.util.Map;

/**
 * @date 2024/4/18 16:14
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
public interface IEventChannel {

    /**
     * 发送事件到消息通道中
     *
     * @param dtEvent
     * @throws Exception
     */
    void sendEventToChannel(DtEvent dtEvent) throws Exception;

    /**
     * 订阅本数字模型监听的事件
     *
     * @param eventUid
     * @param groupId
     * @param consumer
     */
    void subscribeEvent(String eventUid, String groupId, EventConsumer<String, String, Map<Object, Object>> consumer);

    /**
     *
     * @param <T1>
     * @param <T2>
     * @param <T3>
     */
    interface EventConsumer<T1, T2, T3> {
        void apply(T1 t1, T2 t2, T3 t3);
    }
}
