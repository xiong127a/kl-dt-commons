package com.zb.kl.kldtskeleton.eventrouting;

import cn.hutool.core.collection.CollUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtcommons.common.exceptions.CommonException;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtmetadata.metadata.SubscriptionDefinition;
import com.zb.kl.kldtskeleton.entity.DtEvent;
import com.zb.kl.kldtskeleton.entity.EventTopic;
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
    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final IgniteCacheAble igniteCacheAble = SpringContextUtil.getBean(IgniteCacheAble.class);
    PlatformSubscriptionCollection platformSubscriptionCollection = new PlatformSubscriptionCollection();

    private EventRouter() {
    }

    //ThreadPoolExecutor workerPool = ThreadPoolUtil.createThreadPool();

    public Ignite getIgnite() {
        return igniteCacheAble.getIgnite();
    }

    public ClusterGroup getClusterGroup(Set<UUID> ips) {
        return getIgnite().cluster().forNodeIds(ips);
    }

    public static EventRouter getInstance() {
        return EVENT_ROUTER;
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
                DigestUtils.md5Hex(aspectModel.getDigitalTwin().getAbilityCode()
                        + "-" + aspectModel.getDigitalTwin().getCode()
                        + "-" + aspectModel.getDigitalTwinPropertyName());
    }

    public void subscribe(PublisherReference publisher, SubscriberReference subscriber, String eventUid, String eventName) throws StatusCodeException {
        IEventObserver eventObserver = subscriber.getEventObserver();

        String abilityCode;
        if (!(eventObserver instanceof AspectModel aspect)) {
            log.error("EventRouter subscribe error ! Lack abilityCode !");

            return;
        } else {
            abilityCode = aspect.getDigitalTwin().getAbilityCode();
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

    public void cacheSubscribe(String topic, SubscriptionDefinition subscript) throws Exception {
        // 缓存订阅topic
        EventTopic eventTopic;
        Ignite ignite = igniteCacheAble.getIgnite();
        subscript.setUuid(ignite.cluster().localNode().id());

        Object value = igniteCacheAble.getHashValue(Constant.DIGITAL_TWIN_EVENT_TOPIC, topic);
        if(value != null){
            eventTopic = objectMapper.readValue(value.toString(), EventTopic.class);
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
        String json = objectMapper.writeValueAsString(eventTopic);
        log.info("cacheSubscribe {} topic: {},  cacheSubscribe: {}", Constant.DIGITAL_TWIN_EVENT_TOPIC, topic, json);
        igniteCacheAble.addHashValue(Constant.DIGITAL_TWIN_EVENT_TOPIC, topic, json);
    }

    public void cleanSubscriber(SubscriptionDefinition subDef, String abilityCode, String code) throws Exception {
        //TODO: 待完善
        String topic = generateTopic(abilityCode, subDef.getTrigger().getTriggerCode(), subDef.getEventCode(), subDef.getTrigger().getMemberCode(),
                null, subDef.getCode(), code, null);
        Object value = igniteCacheAble.getHashValue(Constant.DIGITAL_TWIN_EVENT_TOPIC, topic);
        if(value == null) {
            // 无topic
            return;
        }
        log.info("cleanSubscriber {} topic: {},  cacheSubscribe: {}", Constant.DIGITAL_TWIN_EVENT_TOPIC, topic, value.toString());
        EventTopic eventTopic = objectMapper.readValue(value.toString(), EventTopic.class);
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
        String json = objectMapper.writeValueAsString(eventTopic);
        log.info("cleanSubscriber {} topic: {},  cacheSubscribe: {}", Constant.DIGITAL_TWIN_EVENT_TOPIC, topic, json);
        igniteCacheAble.addHashValue(Constant.DIGITAL_TWIN_EVENT_TOPIC, topic, json);
    }
}
