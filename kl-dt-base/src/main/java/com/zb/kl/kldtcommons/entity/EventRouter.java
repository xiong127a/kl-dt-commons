package com.zb.kl.kldtcommons.entity;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.zb.kl.kldtcommons.service.IEventChannel;
import com.zb.kl.kldtcommons.service.IEventObserver;
import com.zb.kl.kldtcommons.skeleton.AspectModel;
import com.zb.kl.kldtcommons.utils.ThreadPoolUtil;
import jodd.util.ThreadUtil;
import lombok.extern.slf4j.Slf4j;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.springframework.scheduling.support.SimpleTriggerContext;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.function.Function;

/**
 * @date 2024/4/18 16:13
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Slf4j
public class EventRouter {
    private static final EventRouter EVENT_ROUTER = new EventRouter();

    public static EventRouter getInstance() {
        return EVENT_ROUTER;
    }

    private EventRouter() {
    }

    private final IEventChannel iEventChannel = new RedisStreamChannel();

    ThreadPoolExecutor workerPool = ThreadPoolUtil.createThreadPool();

    PlatformSubscriptionCollection subscriptionCollection = new PlatformSubscriptionCollection();

    public void initialize() {
        log.warn("EventRouter initialize completed !");
    }

    public void start() {
    }

    public void shutdown() {
        workerPool.shutdown();

        log.warn("EventRouter shutdown completed !");
    }

    public void sendEvent(PublisherReference publisher, DtEvent dtEvent) {
        try {
            iEventChannel.sendEventToChannel(dtEvent);
        } catch (Exception e) {
            log.error("EventRouter sendEvent error !", e);
        }
    }

    public void receiveEvent(SubscriberReference subscriber, String eventUid) {
        if (null != subscriber && null != subscriber.getEventObserver()) {
            workerPool.execute(() -> {
                while (true) {
                    try {
                        IEventObserver eventObserver = subscriber.getEventObserver();

                        if (eventObserver instanceof AspectModel) {
                            AspectModel aspectModel = (AspectModel) eventObserver;

                            String groupId = getGroupId(aspectModel);

                            List<DtEvent> dtEvents = iEventChannel.receiveEvent(eventUid, groupId);

                            if (null != dtEvents) {
                                try {
                                    for (DtEvent dtEvent : dtEvents) {
                                        aspectModel.processEvent(dtEvent);
                                    }
                                } catch (Exception e) {
                                    log.error("AspectModel processEvent error !", e);
                                }
                            }
                        }
                    } catch (Exception e) {
                        log.error("handle error !", e);
                    }
                }
            });
        }
    }

    private String getGroupId(AspectModel aspectModel) {
        return aspectModel.getDigitalTwin().getAbilityCenterCode() + "-" + aspectModel.getDigitalTwin().getId() + "-" + aspectModel.getDigitalTwinPropertyId();
    }

    public void subscribe(PublisherReference publisher, SubscriberReference subscriber, String eventUid) {
        IEventObserver eventObserver = subscriber.getEventObserver();

        String abilityId;
        if (eventObserver instanceof AspectModel) {
            abilityId = ((AspectModel) eventObserver).getDigitalTwin().getAbilityCenterCode();
        } else {
            log.error("EventRouter subscribe error ! Lack abilityId !");

            return;
        }

        AbilityCenterSubscriptionCollection centerSubscriptionCollection = subscriptionCollection.computeIfAbsent(Long.valueOf(abilityId), id -> new AbilityCenterSubscriptionCollection());

        SubscriptionCollection subscriptionCollection = centerSubscriptionCollection.computeIfAbsent(publisher, publisherReference -> new SubscriptionCollection());

        Set<SubscriberReference> subscriberReferences = subscriptionCollection.computeIfAbsent(eventUid, s -> Sets.newHashSet());

        subscriberReferences.add(subscriber);
    }

    public void cancelSubByPublisher(PublisherReference publisher) {

    }

    public void cancelSubBySubscriber(SubscriberReference subscriber) {
        IEventObserver eventObserver = subscriber.getEventObserver();

        String abilityId;
        if (eventObserver instanceof AspectModel) {//todo nullpointer ((AspectModel) eventObserver).getDigitalTwin() is null
            abilityId = ((AspectModel) eventObserver).getDigitalTwin().getAbilityCenterCode();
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
                    }

                }
            }
        }
    }
}
