package com.zb.kl.kldtskeleton.eventrouting;

import cn.hutool.core.collection.CollUtil;
import com.google.common.collect.Sets;
import com.zb.kl.kldtskeleton.entity.*;
import com.zb.kl.kldtskeleton.service.IEventChannel;
import com.zb.kl.kldtskeleton.service.IEventObserver;
import com.zb.kl.kldtskeleton.skeleton.AspectModel;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/**
 * @date 2024/4/18 16:13
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Slf4j
public class EventRouter {
    private static final EventRouter EVENT_ROUTER = new EventRouter();

    private static final Set<String> GROUP_SET = new HashSet<>();
    private final IEventChannel iEventChannel = new RedisStreamChannel();
    PlatformSubscriptionCollection subscriptionCollection = new PlatformSubscriptionCollection();

    private EventRouter() {
    }

    //ThreadPoolExecutor workerPool = ThreadPoolUtil.createThreadPool();

    public static EventRouter getInstance() {
        return EVENT_ROUTER;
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

    public void sendEvent(PublisherReference publisher, DtEvent dtEvent) {
        try {
            iEventChannel.sendEventToChannel(dtEvent);
        } catch (Exception e) {
            log.error("EventRouter sendEvent error !", e);
        }
    }

    /*private void dispatchEvent(DtEvent event) throws Exception {

        if (null == event) {

            return;
        }

        String eventUid = event.getEventUid(false);

        if (null != subscriber && null != subscriber.getEventObserver()) {
            workerPool.execute(() -> {
                while (true) {
                    try {
                        IEventObserver eventObserver = subscriber.getEventObserver();

                        if (eventObserver instanceof AspectModel aspectModel) {

                            String groupId = getGroupId(aspectModel);

                            //List<DtEvent> dtEvents = iEventChannel.receiveEvent(eventUid, groupId);

                            iEventChannel.subscribeEvent(eventUid, groupId, (key, value) -> {

                                DtEvent event =  DtEvent.deserialize(value);

                                try {
                                    eventObserver.processEvent(event);
                                } catch (Exception e) {
                                    log.error("AspectModel processEvent error !", e);
                                }
                            });

                            *//*if (null != dtEvents) {
                                try {
                                    for (DtEvent dtEvent : dtEvents) {
                                        aspectModel.processEvent(dtEvent);
                                    }
                                } catch (Exceptione) {
                                    log.error("AspectModel processEvent error !", e);
                                }
                            }*//*
                        }
                    } catch (Exception e) {
                        log.error("handle error !", e);
                    }
                }
            });
        }
    }*/

    private String getGroupId(AspectModel aspectModel, String eventUID) {
        return eventUID +
                "#" +
                DigestUtils.md5Hex(aspectModel.getDigitalTwin().getAbilityCode()
                        + "-" + aspectModel.getDigitalTwin().getCode()
                        + "-" + aspectModel.getDigitalTwinPropertyName());
    }

    public void subscribe(PublisherReference publisher, SubscriberReference subscriber, String eventUid) {

        IEventObserver eventObserver = subscriber.getEventObserver();

        String abilityId;
        if (eventObserver instanceof AspectModel aspect) {
            abilityId = ((AspectModel) eventObserver).getDigitalTwin().getAbilityCode();
        } else {
            log.error("EventRouter subscribe error ! Lack abilityId !");

            return;
        }

        AbilityCenterSubscriptionCollection centerSubscriptionCollection = subscriptionCollection.computeIfAbsent(Long.valueOf(abilityId), id -> new AbilityCenterSubscriptionCollection());

        SubscriptionCollection subscriptionCollection = centerSubscriptionCollection.computeIfAbsent(publisher, publisherReference -> new SubscriptionCollection());

        Set<SubscriberReference> subscriberReferences = subscriptionCollection.computeIfAbsent(eventUid, s -> Sets.newHashSet());
        subscriberReferences.add(subscriber);

        String groupId = getGroupId(aspect, eventUid);

        if (GROUP_SET.add(groupId)) {

            iEventChannel.subscribeEvent(eventUid, groupId, (eventID, groupID, msg) -> {

                /*ThreadLocalUtil.setLocalStoreInfo(LocalStoreInfo.builder()
                        .abilityCode(aspect.getDigitalTwin().getAbilityCode())
                        .twinCode(aspect.getDigitalTwin().getName()).build());*/
                try {
                    DtEvent event = DtEvent.deserialize(msg);
                    eventObserver.processEvent(event);
                    //dispatchEvent(event);
                } catch (Exception e) {
                    log.error("AspectModel processEvent error !", e);
                }
            });
        }
    }

    public void cancelSubByPublisher(PublisherReference publisher) {
        //Need implement this method

        throw new UnsupportedOperationException();
    }

    //Need implement this method
    public void cancelSubBySubscriber(SubscriberReference subscriber) {
        IEventObserver eventObserver = subscriber.getEventObserver();

        String abilityId;
        if (eventObserver instanceof AspectModel) {//todo nullpointer ((AspectModel) eventObserver).getDigitalTwin() is null
            abilityId = ((AspectModel) eventObserver).getDigitalTwin().getAbilityCode();
        } else {
            log.error("EventRouter cancelSubBySubscriber error ! Lack abilityId !");

            return;
        }

        AbilityCenterSubscriptionCollection abilityCenterSubscriptionCollection = subscriptionCollection.get(Long.parseLong(abilityId));

        Collection<SubscriptionCollection> subscriptionCollections = abilityCenterSubscriptionCollection.values();

        if (CollUtil.isNotEmpty(subscriptionCollection)) {
            for (SubscriptionCollection subscription : subscriptionCollections) {

                Collection<Set<SubscriberReference>> subscriberReferences = subscription.values();

                if (CollUtil.isNotEmpty(subscriberReferences)) {
                    for (Set<SubscriberReference> subscriberReferenceSet : subscriberReferences) {
                        subscriberReferenceSet.remove(subscriber);

                        //TODO: need destroy the channel
                        //iEventChannel.cancelSubscribe();
                    }

                }
            }
        }
    }
}
