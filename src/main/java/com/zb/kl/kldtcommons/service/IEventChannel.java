package com.zb.kl.kldtcommons.service;

import com.zb.kl.kldtcommons.entity.DtEvent;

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
}
