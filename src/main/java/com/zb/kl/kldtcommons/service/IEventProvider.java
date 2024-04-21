package com.zb.kl.kldtcommons.service;

import cn.hutool.core.date.DateTime;
import com.zb.kl.kldtcommons.metadata.EventDefinition;
import com.zb.kl.kldtcommons.types.collections.KVCollection;

import java.util.Map;

/**
 * @date 2024/4/18 16:07
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
public interface IEventProvider {
    /***
     * 发送事件
     *
     * @param eventCode
     * @param dateTime
     * @param kvCollection
     * @throws Exception
     */
    void fireEvent(String eventCode, DateTime dateTime, KVCollection kvCollection) throws Exception;

    /***
     * 发送事件
     *
     * @param eventDefinition
     * @param dateTime
     * @param kvCollection
     * @throws Exception
     */
    void fireEvent(EventDefinition eventDefinition, DateTime dateTime, KVCollection kvCollection) throws Exception;

    /**
     * 获取事件定义列表
     *
     * @return
     */
    Map<String,EventDefinition> getEventDefinitions();

    /**
     * 根据事件名称获取事件定义信息
     *
     * @param eventName
     * @return
     */
    EventDefinition getEventDefinition(String eventName);
}
