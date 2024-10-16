package com.zb.kl.kldtskeleton.eventrouting;

import cn.hutool.core.collection.CollUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.google.common.collect.Sets;
import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtcommons.common.exceptions.CommonException;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtskeleton.entity.DtEvent;
import com.zb.kl.kldtskeleton.service.IEventChannel;
import com.zb.kl.kldtskeleton.service.IEventObserver;
import com.zb.kl.kldtskeleton.skeleton.AspectModel;
import com.zb.kl.kldtskeleton.skeleton.DigitalTwin;
import com.zb.kl.kldtskeleton.utils.IgniteCacheAble;
import com.zb.kl.kldtskeleton.utils.SpringContextUtil;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.ignite.Ignite;
import org.apache.ignite.cluster.ClusterGroup;

import java.io.Serial;
import java.io.Serializable;
import java.util.*;

/**
 * @date 2024/4/18 16:13
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Data
@Slf4j
public class EventRouter implements Serializable {
    private static final EventRouter EVENT_ROUTER = new EventRouter();

    private static final Set<String> GROUP_SET = new HashSet<>();
    private static IEventChannel iEventChannel = null;
    private static final ObjectMapper objectMapper;
    private final Ignite ignite = SpringContextUtil.getBean(Ignite.class);
    private static final IgniteCacheAble igniteCacheAble = SpringContextUtil.getBean(IgniteCacheAble.class);
    PlatformSubscriptionCollection platformSubscriptionCollection = new PlatformSubscriptionCollection();

    private EventRouter() {
    }

    static {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
    }

    //ThreadPoolExecutor workerPool = ThreadPoolUtil.createThreadPool();

    public ClusterGroup getClusterGroup(Set<UUID> ips) {
        return getIgnite().cluster().forNodeIds(ips);
    }

    public static EventRouter getInstance() {
        return EVENT_ROUTER;
    }

    public IgniteCacheAble getIgniteCacheAble() {
        return igniteCacheAble;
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


    //TODO: 后续需要根据事件触发者、订阅者

    /**
     *
     * @param abilityCode 能力中心code
     * @param triggerCode 触发者孪生体/数据源code
     * @param eventCode 事件code
     * @param memberCode 属性/服务code
     * @param triggerEntityCode 触发者实体code
     * @param subscriptionCode 订阅者code
     * @param subscriberCode 订阅者孪生体code
     * @param subscriberEntityCode 订阅者实体code
     * @return
     */
    public String generateTopic(String abilityCode, String triggerCode, String eventCode, String memberCode,
                                String triggerEntityCode,
                                String subscriptionCode, String subscriberCode, String subscriberEntityCode) {
        if (null == triggerCode || null == eventCode) {
            log.error("Generate event topic lack triggerCode eventCode");

            return null;
        }

        String topic = String.format("%s#%s", triggerCode, eventCode);

        return topic;
    }

    /*public String generateTopic(SubscriptionDefinition subscriptionDefinition) {
        SubscriptionDefinition.Trigger trigger = subscriptionDefinition.getTrigger();
        SubscriptionDefinition.Subscriber subscriber = subscriptionDefinition.getSubscriber();

        String topicFormat = String.format("%s#%s#%s#%s#%s#%s", subscriptionDefinition.getEventCode(),
                trigger.getEntitySetType(), trigger.getEntitySet(),
                subscriptionDefinition.getCode(), subscriber.getEntitySetType(), subscriber.getEntitySet());

        return MD5.create().digestHex16(topicFormat);
    }*/


    public void sendEvent(PublisherReference publisher, DtEvent dtEvent, Set<UUID> ips) {
        try {
            ClusterGroup clusterGroup = getClusterGroup(ips);
            iEventChannel.sendEventToChannel(dtEvent, clusterGroup);
        } catch (Exception e) {
            log.error("EventRouter sendEvent error !", e);
        }
    }

    private String getGroupId(AspectModel aspectModel, String eventUID) {
        return eventUID +
                "#" +
                DigestUtils.md5Hex(//aspectModel.getDigitalTwin().getAbilityCode()
                        Constant.DEFAULT_ABILITY_CENTER_CODE
                                + "-" + aspectModel.getDigitalTwin().getCode()
                                + "-" + aspectModel.getDigitalTwinPropertyName());
    }

    public void subscribe(PublisherReference publisher, SubscriberReference subscriber, String eventUid, String eventName) throws StatusCodeException {
        IEventObserver eventObserver = subscriber.getEventObserver();

        String abilityCode = Constant.DEFAULT_ABILITY_CENTER_CODE;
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

    public void cancelSubscribeByTopic(String topic) {
        iEventChannel.cancelSubscribe(topic);
    }

    public void subscribe(String topic, DigitalTwin digitalTwin) {
        //以孪生体粒度向事件总线发起订阅（在订阅回调处理中遍历topic订阅者集合的processEvent方法）
        iEventChannel.subscribeEvent(topic, digitalTwin, new IEventChannel.EventConsumer<String, String, Map<Object, Object>>() {

            @Serial
            private static final long serialVersionUID = -7758290537055876268L;

            @Override
            public void apply(String s, String s2, Map<Object, Object> msg) {
                try {
                    DtEvent dtEvent = DtEvent.deserialize(msg);
                    digitalTwin.processEvent(dtEvent);
                } catch (Exception e) {
                    log.error("Digital twin process topic [{}] error.", topic);
                }
            }
        });
    }
}
