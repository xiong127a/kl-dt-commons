package com.zb.kl.kldtskeleton.service;

import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtskeleton.entity.DtEvent;
import com.zb.kl.kldtskeleton.eventrouting.SubscriberReference;
import com.zb.kl.kldtskeleton.skeleton.DigitalTwin;
import org.apache.ignite.cluster.ClusterGroup;

import java.io.Serializable;
import java.util.Map;

/**
 * @date 2024/4/18 16:14
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

public interface IEventChannel extends Serializable {

    /**
     * 发送事件到消息通道中
     *
     * @param dtEvent
     * @throws Exception
     */
    void sendEventToChannel(DtEvent dtEvent) throws Exception;

    void sendEventToChannel(DtEvent dtEvent, ClusterGroup clusterGroup) throws Exception;

    /**
     * 订阅本数字模型监听的事件
     *
     * @param subscriber
     * @param eventUid
     * @param groupId
     * @param eventName
     * @param consumer
     */
    void subscribeEvent(SubscriberReference subscriber, String eventUid, String groupId, String eventName, EventConsumer<String, String, Map<Object, Object>> consumer) throws StatusCodeException;

    /**
     * 取消通道订阅
     *
     * @param subscriber
     */
    void cancelSubscribe(SubscriberReference subscriber) throws StatusCodeException;

    void cancelSubscribe(String topic,DigitalTwin digitalTwin);

    void subscribeEvent(String topic, DigitalTwin digitalTwin, EventConsumer<String, String, Map<Object,Object>> eventConsumer);

    /**
     *
     * @param <T1>
     * @param <T2>
     * @param <T3>
     */
    interface EventConsumer<T1, T2, T3> extends Serializable{
        void apply(T1 t1, T2 t2, T3 t3);
    }
}
