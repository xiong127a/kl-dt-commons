package com.zb.kl.kldtcommons.service;

import com.zb.kl.kldtcommons.entity.DtEvent;

import java.util.List;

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
     * @return
     */
    List<DtEvent> receiveEvent(String eventUid, String groupId);
}
