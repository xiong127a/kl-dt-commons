package com.zb.kl.kldtskeleton.service;

import cn.hutool.core.date.DateTime;
import com.zb.kl.kldtmetadata.metadata.EventDefinition;
import com.zb.kl.kldtmetadata.types.DataSet;

import java.util.Map;

/**
 * @date 2024/4/18 16:07
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
public interface IEventProvider {

    /**
     * 数字系统id
     * @return
     */
    String getId();

    /***
     * 发送事件
     *
     * @param eventCode
     * @param dateTime
     * @param dataSet
     * @throws Exception
     */
    void fireEvent(String eventCode, DateTime dateTime, DataSet dataSet) throws Exception;

    /***
     * 发送事件
     *
     * @param eventDefinition
     * @param dateTime
     * @param dataSet
     * @throws Exception
     */
    void fireEvent(EventDefinition eventDefinition, DateTime dateTime, DataSet dataSet) throws Exception;

    /**
     * 获取事件定义列表
     *
     * @return
     */
    Map<String, EventDefinition> getEventDefinitions();

    /**
     * 根据事件名称获取事件定义信息
     *
     * @param eventName
     * @return
     */
    EventDefinition getEventDefinition(String eventName);

}
