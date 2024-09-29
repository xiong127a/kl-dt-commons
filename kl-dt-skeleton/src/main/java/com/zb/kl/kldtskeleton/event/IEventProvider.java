package com.zb.kl.kldtskeleton.event;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateTime;
import com.google.common.collect.Lists;
import com.zb.kl.kldtcommons.common.attr.AttrDynamic;
import com.zb.kl.kldtmetadata.metadata.EventDefinition;
import com.zb.kl.kldtmetadata.metadata.FieldDefinition;
import com.zb.kl.kldtmetadata.metadata.SubscriptionDefinition;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtskeleton.entity.DtEvent;
import com.zb.kl.kldtskeleton.entity.EventTopic;
import com.zb.kl.kldtskeleton.eventrouting.EventRouter;
import com.zb.kl.kldtskeleton.skeleton.BaseSkeleton;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import org.slf4j.Logger;

import java.util.*;

/**
 * @Author: wyt
 * @CreateTime: 2024-09-27  16:10
 * @Description: TODO
 */
public interface IEventProvider {

    EventRouter getEventRouter();

    BaseSkeleton getSkeleton();

    String getCacheKey();

    Logger getLogger();

    /**
     * 获取事件定义列表
     * @return
     */
    Map<String, EventDefinition> getEventDefinitions();

    void eventHandler(AttrDynamic params);

    /***
     * 缓存订阅 与事件绑定关系
     * @param topic
     * @param subscript
     * @throws Exception
     */
    default void cacheSubscribe(String topic, SubscriptionDefinition subscript) throws Exception {
        // 缓存订阅topic
        EventTopic eventTopic;
        subscript.setUuid(getEventRouter().getIgnite().cluster().localNode().id());

        Object value = getEventRouter().getIgniteCacheAble().getHashValue(getCacheKey(), topic);
        if(value != null){
            eventTopic = getEventRouter().getObjectMapper().readValue(value.toString(), EventTopic.class);
            List<SubscriptionDefinition> list = eventTopic.getSubscribedEventCodes().get(subscript.getTrigger().getMemberCode());
            if(CollUtil.isNotEmpty(list)){
                // 如果该订阅者已经订阅过该事件，则不再订阅
                List<String> subCodeList = list.stream().map(SubscriptionDefinition::getCode).toList();
                if(!subCodeList.contains(subscript.getCode())){
                    list.add(subscript);
                }else{
                    // 更新uuid
                    for(SubscriptionDefinition definition : list){
                        if(definition.getCode().equals(subscript.getCode())){
                            definition.setUuid(subscript.getUuid());
                            break;
                        }
                    }
                }
            }else{
                list.add(subscript);
            }
        }else{
            eventTopic = new EventTopic().setTopic(topic);
            List<SubscriptionDefinition> subscriptCodes = eventTopic.getSubscribedEventCodes().computeIfAbsent(subscript.getTrigger().getMemberCode(), k -> Lists.newArrayList());
            subscriptCodes.add(subscript);
        }
        String json = getEventRouter().getObjectMapper().writeValueAsString(eventTopic);
        getLogger().info("cacheSubscribe " + getCacheKey() + " topic: " + topic + ",  cacheSubscribe: " + json);
        getEventRouter().getIgniteCacheAble().addHashValue(getCacheKey(), topic, json);
    }

    default void cleanSubscriber(SubscriptionDefinition subDef, String abilityCode, String code) throws Exception {
        //TODO: 待完善
        String topic = getEventRouter().generateTopic(abilityCode, subDef.getTrigger().getTriggerCode(), subDef.getEventCode(), subDef.getTrigger().getMemberCode(),
                null, subDef.getCode(), code, null);
        Object value = getEventRouter().getIgniteCacheAble().getHashValue(getCacheKey(), topic);
        if(value == null) {
            // 无topic
            return;
        }
        getLogger().info("cleanSubscriber "+getCacheKey()+" topic: "+topic+",  cacheSubscribe: "+value);
        EventTopic eventTopic = getEventRouter().getObjectMapper().readValue(value.toString(), EventTopic.class);
        Map<String, List<SubscriptionDefinition>> subscribedEventCodes = eventTopic.getSubscribedEventCodes();
        List<SubscriptionDefinition> subscribedCodes = subscribedEventCodes.get(subDef.getTrigger().getMemberCode());
        // 删除该订阅者
        Iterator<SubscriptionDefinition> iterator = subscribedCodes.iterator();
        while (iterator.hasNext()){
            if(iterator.next().getCode().equals(subDef.getCode())){
                iterator.remove();
                break;
            }
        }
        if(subscribedCodes.isEmpty()){
            subscribedEventCodes.remove(subDef.getTrigger().getMemberCode());
        }
        String json = getEventRouter().getObjectMapper().writeValueAsString(eventTopic);
        getLogger().info("cleanSubscriber "+getCacheKey()+" topic: "+topic+",  cacheSubscribe: "+json);
        getEventRouter().getIgniteCacheAble().addHashValue(getCacheKey(), topic, json);
    }

    /***
     * 发送事件
     * @param eventCode
     * @param dataSet
     */
    default void fireEvent(String eventCode, DataSet dataSet, Set<UUID> ips) {
        EventDefinition eventDefinition = getEventDefinition(eventCode);
        if (eventDefinition == null) {
            return;
        }
        List<FieldDefinition> fields = eventDefinition.getFields();
        DataSet eventData = DataSet.fromFieldDefinitions(fields, dataSet);
        DtEvent dtEvent = DtEvent.builder()
                .abilityCode(ThreadLocalUtil.getAbilityCode())
                .triggerCode(getSkeleton().getCode())
                .triggerEntityCode(ThreadLocalUtil.getEntityCode())
                .eventCode(eventDefinition.getCode())
                .sourceEntityCode(ThreadLocalUtil.getEntityCode())
                .sourceType(getSkeleton().getModelType())
                .eventTime(DateTime.now())
                .eventData(eventData)
                .build();
        getEventRouter().sendEvent(null, dtEvent, ips);
    }

    /**
     * 根据事件名称获取事件定义信息
     * @param eventName
     * @return
     */
    default EventDefinition getEventDefinition(String eventName){
        Map<String, EventDefinition> eventDefinitionMap = getEventDefinitions();
        if (eventDefinitionMap == null) {

            return null;
        }
        return eventDefinitionMap.get(eventName);
    }
}
