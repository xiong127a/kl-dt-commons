package com.zb.kl.kldtskeleton.eventrouting;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.google.common.collect.Sets;
import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtcommons.common.exceptions.CommonException;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtmetadata.types.collections.KVCollectionList;
import com.zb.kl.kldtskeleton.entity.DtEvent;
import com.zb.kl.kldtskeleton.entity.LocalStoreInfo;
import com.zb.kl.kldtskeleton.service.IEventChannel;
import com.zb.kl.kldtskeleton.service.IEventObserver;
import com.zb.kl.kldtskeleton.skeleton.AspectModel;
import com.zb.kl.kldtskeleton.skeleton.DigitalTwin;
import com.zb.kl.kldtskeleton.utils.DigitalEntityReserver;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.ignite.cluster.ClusterGroup;

import java.io.Serializable;
import java.util.*;

/**
 * @date 2024/4/18 16:13
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Getter
@Slf4j
public class EventRouter implements Serializable {
    private static final EventRouter EVENT_ROUTER = new EventRouter();

    private final MatchTree matchTree;
    private static final Set<String> GROUP_SET = new HashSet<>();
    private static IEventChannel iEventChannel = null;
    private static final ObjectMapper objectMapper;
    PlatformSubscriptionCollection platformSubscriptionCollection = new PlatformSubscriptionCollection();

    private EventRouter() {
        matchTree = new MatchTree(this);
    }

    static {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
    }

    public static EventRouter getInstance() {
        return EVENT_ROUTER;
    }

    public ObjectMapper getObjectMapper() {
        return objectMapper;
    }

    static {
        try {
            iEventChannel = Class.forName("com.zb.kl.eventrouting.IgniteChannel").asSubclass(IEventChannel.class).getDeclaredConstructor().newInstance();
        } catch (ClassNotFoundException notFoundException) {
            log.info("Only engine need implement this interface. Ignore it.");
        } catch (Exception e) {
            log.error("Init iEventChannel error.", e);
            throw CommonException.error("Init iEventChannel error.", e);
        }
    }

    public void initialize() {
        log.warn("EventRouter initialize completed !");
    }

    public void start() {
        //need implement

        throw new UnsupportedOperationException();
    }

    public void shutdown() {
//        workerPool.shutdown();

        log.warn("EventRouter shutdown completed !");
    }

    /**
     *
     * @param triggerCode 触发者孪生体/数据源code
     * @param eventCode 事件code
     * @return
     */
    public String generateTopic(String triggerCode, String eventCode) {
        if (null == triggerCode || null == eventCode) {
            log.error("Generate event topic lack triggerCode eventCode");

            return null;
        }
        return String.format("%s#%s", triggerCode, eventCode);
    }


    public void sendEvent(PublisherReference publisher, DtEvent dtEvent) {
        try {
            iEventChannel.sendEventToChannel(dtEvent);
        } catch (Exception e) {
            log.error("EventRouter sendEvent error !", e);
        }
    }

    public void sendEvent(String cacheKey, DtEvent dtEvent) {
        try {
            // 获取该订阅者对应的memberCode
            String memberCode = null;
            if (cacheKey.contains(Constant.DIGITAL_TWIN_PROPERTY_CHANGE_EVENT) || cacheKey.contains(Constant.DIGITAL_TWIN_PROPERTY_UPDATE_EVENT)) {
                KVCollectionList list = dtEvent.getEventData().getData();

                if (CollUtil.isNotEmpty(list)) {
                    memberCode = Objects.requireNonNull(list.getFirstRow()).getStringValue("propertyCode");
                }
            }
            // 获取该订阅者所在集群
            ClusterGroup clusterGroup = null;
            Set<UUID> uuids = matchTree.isEventSubscribe(cacheKey, memberCode);
            if (null == uuids){
                log.info("This event[cacheKey={}] has no subscribers so it does not need to be sent.",cacheKey);
                return;
            }
            if (!uuids.isEmpty()) {
                clusterGroup = matchTree.getClusterGroup(uuids);
            }
            LocalStoreInfo newStoreInfo = LocalStoreInfo.builder()
                    .abilityCode(ThreadLocalUtil.getAbilityCode())
                    .twinCode(Constant.ORGANIZATION)
                    .entityCode(ThreadLocalUtil.getEntityCode())
                    .entityDataId(ThreadLocalUtil.getEntityCode())
                    .sessionId(ThreadLocalUtil.getSessionId())
                    .build();
            try (DigitalEntityReserver ignored = new DigitalEntityReserver(newStoreInfo)) {
                iEventChannel.sendEventToChannel(dtEvent, clusterGroup);
            }
            log.info("Send event to channel success ! cacheKey={}, uuids={}", cacheKey, uuids);
        } catch (Exception e) {
            log.error("EventRouter sendEvent error !", e);
        }
    }

    /**
     * 校验memberCode是否为all
     * @param memberCode
     * @return
     */
    public boolean memberCodeIsSendAll(String memberCode) {
        if (StrUtil.isEmpty(memberCode)) {
            return false;
        }
        String[] array = memberCode.split("#");
        if (array.length <= 1) {
            return false;
        }
        return "all".equals(array[1]);
    }

    private String getGroupId(AspectModel aspectModel, String eventUID) {
        return eventUID +
                "#" +
                DigestUtils.md5Hex(//aspectModel.getDigitalTwin().getAbilityCode()
                        ""
                                + "-" + aspectModel.getDigitalTwin().getCode()
                                + "-" + aspectModel.getDigitalTwinPropertyName());
    }

    public void subscribe(PublisherReference publisher, SubscriberReference subscriber, String eventUid, String eventName) throws StatusCodeException {
        IEventObserver eventObserver = subscriber.getEventObserver();

        String abilityCode = "";
        if (!(eventObserver instanceof AspectModel aspect)) {
            log.error("EventRouter subscribe error ! Lack abilityCode !");

            return;
        } else {
//            abilityCode = aspect.getDigitalTwin().getAbilityCode();
        }

        AbilityCenterSubscriptionCollection centerSubscriptionCollection = platformSubscriptionCollection.computeIfAbsent(Long.valueOf(abilityCode), id -> new AbilityCenterSubscriptionCollection());

        SubscriptionCollection subscriptionCollection = centerSubscriptionCollection.computeIfAbsent(publisher, publisherReference -> new SubscriptionCollection());

        Set<SubscriberReference> subscriberReferences = subscriptionCollection.computeIfAbsent(eventUid, s -> Sets.newHashSet());
        subscriberReferences.add(subscriber);

        String groupId = getGroupId(aspect, eventUid);

//        if (GROUP_SET.add(groupId + aspect.getDigitalTwin().getProcessCode())) {

        iEventChannel.subscribeEvent(subscriber, eventUid, groupId, eventName, (eventID, groupID, msg) -> {
            try {
                DtEvent event = DtEvent.deserialize(msg);
                eventObserver.processEvent(event);
            } catch (Exception e) {
                log.error("AspectModel processEvent error !", e);
            }
        });

//        }
    }

    public void cancelSubByPublisher(PublisherReference publisher) {
        //Need implement this method

        throw new UnsupportedOperationException();
    }

    public void cancelSubBySubscriber(SubscriberReference subscriber) throws Exception {
        IEventObserver eventObserver = subscriber.getEventObserver();

        if (!(eventObserver instanceof AspectModel aspect)) {
            log.error("EventRouter cancelSubBySubscriber error ! Lack abilityCode !");

            return;
        }

        Iterator<Map.Entry<Long, AbilityCenterSubscriptionCollection>> entryIterator = platformSubscriptionCollection.entrySet().iterator();
        while (entryIterator.hasNext()) {
            Map.Entry<Long, AbilityCenterSubscriptionCollection> abilityCenterSubscriptionCollectionEntry = entryIterator.next();
            Long abilityCodeLong = abilityCenterSubscriptionCollectionEntry.getKey();
            AbilityCenterSubscriptionCollection abilityCenterSubscriptionCollection = abilityCenterSubscriptionCollectionEntry.getValue();

            Iterator<Map.Entry<PublisherReference, SubscriptionCollection>> publisherReferenceSubscriptionCollectionEntryIterator = abilityCenterSubscriptionCollection.entrySet().iterator();
            if (publisherReferenceSubscriptionCollectionEntryIterator.hasNext()) {
                Map.Entry<PublisherReference, SubscriptionCollection> publisherReferenceSubscriptionCollectionEntry = publisherReferenceSubscriptionCollectionEntryIterator.next();
                PublisherReference publisherReference = publisherReferenceSubscriptionCollectionEntry.getKey();
                SubscriptionCollection subscriptionCollection = publisherReferenceSubscriptionCollectionEntry.getValue();

                Iterator<Map.Entry<String, Set<SubscriberReference>>> subscriberReferencesEntryIterator = subscriptionCollection.entrySet().iterator();
                if (subscriberReferencesEntryIterator.hasNext()) {
                    Map.Entry<String, Set<SubscriberReference>> subscriberReferencesEntry = subscriberReferencesEntryIterator.next();
                    String eventUid = subscriberReferencesEntry.getKey();
                    Set<SubscriberReference> subscriberReferences = subscriberReferencesEntry.getValue();

                    Iterator<SubscriberReference> subscriberReferenceIterator = subscriberReferences.iterator();
                    if (subscriberReferenceIterator.hasNext()) {
                        SubscriberReference subscriberReference = subscriberReferenceIterator.next();

                        if (subscriber.hashCode() == subscriberReference.hashCode() && subscriber.equals(subscriberReference)) {
                            subscriberReferences.remove(subscriber);
                            iEventChannel.cancelSubscribe(subscriber);
                        }
                    }

                    if (CollUtil.isEmpty(subscriberReferences)) {
                        subscriptionCollection.remove(eventUid);
                    }
                }

                if (CollUtil.isEmpty(subscriptionCollection)) {
                    abilityCenterSubscriptionCollection.remove(publisherReference);
                }
            }

            if (CollUtil.isEmpty(abilityCenterSubscriptionCollection)) {
                platformSubscriptionCollection.remove(abilityCodeLong);
            }
        }

        /*for (SubscriptionDefinition subscriptionDefinition : aspect.getSubscriptionDefinitions().values()) {
            String eventUid = subscriptionDefinition.generateEventUid(aspect.getDigitalSystemID());
            String groupId = getGroupId(aspect, eventUid);
            GROUP_SET.remove(groupId + aspect.getDigitalTwin().getProcessCode());
        }*/
    }

    public void cancelSubscribeByTopic(String topic,DigitalTwin digitalTwin) {
        iEventChannel.cancelSubscribe(topic, digitalTwin);
    }

    public void subscribe(String topic, DigitalTwin digitalTwin) {
        //以孪生体粒度向事件总线发起订阅（在订阅回调处理中遍历topic订阅者集合的processEvent方法）
        iEventChannel.subscribeEvent(topic, digitalTwin, new IEventChannel.EventConsumer<String, String, Map<Object, Object>>() {
            @Override
            public void apply(String s, String s2, Map<Object, Object> msg) {

                //TODO: need remove log before publish
                log.info("Digital twin[{}] received event message [{}] from Topic[{}].", digitalTwin.getCode(), msg, topic);
                try {
                    DtEvent dtEvent = DtEvent.deserialize(msg);
                    digitalTwin.processEvent(dtEvent);
                } catch (Exception e) {
                    log.error("Digital twin[{}] process topic [{}] event message[{}] failed.", digitalTwin.getCode(), topic, msg);
                }
            }
        });
    }
}
