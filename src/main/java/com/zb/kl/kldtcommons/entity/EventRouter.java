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

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Set;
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

    ThreadPoolExecutor workerPool;

    PlatformSubscriptionCollection subscriptionCollection;

    public void initialize() {
        workerPool = ThreadPoolUtil.createThreadPool();
        subscriptionCollection = new PlatformSubscriptionCollection();

        log.warn("EventRouter initialize completed !");
    }

    public void start() {
        BlockingQueueChannel queueChannel = BlockingQueueChannel.getInstance();

        queueChannel.listenChannel();

        log.warn("EventRouter start completed !");
    }

    public void shutdown() {
        workerPool.shutdown();

        log.warn("EventRouter shutdown completed !");
    }

    public void sendEvent(PublisherReference publisher, DtEvent dtEvent) {
        IEventChannel queueChannel = BlockingQueueChannel.getInstance();

        try {
            queueChannel.sendEventToChannel(dtEvent);
        } catch (Exception e) {
            log.error("EventRouter sendEvent error !", e);
        }
    }

    public void dispatchEvent(DtEvent dtEvent) {
        String abilityId = dtEvent.getAbilityId();

        if (StrUtil.isBlank(abilityId)) {
            log.error("EventRouter dispatchEvent error ! DtEvent lack abilityId !");

            return;
        }

        AbilityCenterSubscriptionCollection abilityCenterSubscriptionCollection = subscriptionCollection.get(Integer.parseInt(abilityId));
        if (CollUtil.isNotEmpty(abilityCenterSubscriptionCollection)) {

            Collection<SubscriptionCollection> subscriptionCollections = abilityCenterSubscriptionCollection.values();

            if (CollUtil.isNotEmpty(subscriptionCollections)) {

                for (SubscriptionCollection subscription : subscriptionCollections) {

                    Set<SubscriberReference> subscriberReferences = subscription.get(dtEvent.getEventUid());

                    if (CollUtil.isNotEmpty(subscriberReferences)) {

                        for (SubscriberReference subscriberReference : subscriberReferences) {
                            IEventObserver eventObserver = subscriberReference.getEventObserver();

                            workerPool.submit(() -> {
                                try {
                                    eventObserver.processEvent(dtEvent);
                                } catch (Exception e) {
                                    log.error("EventRouter dispatchEvent error ! Aspect model processEvent error !", e);
                                }
                            });
                        }
                    }
                }
            }
        }

    }

    public void subscribe(PublisherReference publisher, SubscriberReference subscriber, String eventUid) {
        IEventObserver eventObserver = subscriber.getEventObserver();

        String abilityId;
        if (eventObserver instanceof AspectModel) {
            abilityId = ((AspectModel) eventObserver).getCenter();
        } else {
            log.error("EventRouter subscribe error ! Lack abilityId !");

            return;
        }

        AbilityCenterSubscriptionCollection centerSubscriptionCollection = subscriptionCollection.computeIfAbsent(Integer.valueOf(abilityId), integer -> new AbilityCenterSubscriptionCollection());

        SubscriptionCollection subscriptionCollection = centerSubscriptionCollection.computeIfAbsent(publisher, publisherReference -> new SubscriptionCollection());

        Set<SubscriberReference> subscriberReferences = subscriptionCollection.computeIfAbsent(eventUid, s -> Sets.newHashSet());

        subscriberReferences.add(subscriber);
    }

    public void cancelSubByPublisher(PublisherReference publisher) {

    }

    public void cancelSubBySubscriber(SubscriberReference subscriber) {
        IEventObserver eventObserver = subscriber.getEventObserver();

        String abilityId;
        if (eventObserver instanceof AspectModel) {
            abilityId = ((AspectModel) eventObserver).getCenter();
        } else {
            log.error("EventRouter cancelSubBySubscriber error ! Lack abilityId !");

            return;
        }

        AbilityCenterSubscriptionCollection abilityCenterSubscriptionCollection = subscriptionCollection.get(Integer.parseInt(abilityId));

        Collection<SubscriptionCollection> subscriptionCollections = abilityCenterSubscriptionCollection.values();

        if (CollUtil.isNotEmpty(subscriptionCollection)){
            for (SubscriptionCollection subscription : subscriptionCollections) {

                Collection<Set<SubscriberReference>> subscriberReferences = subscription.values();

                if (CollUtil.isNotEmpty(subscriberReferences)){
                    for (Set<SubscriberReference> subscriberReferenceSet : subscriberReferences) {
                        subscriberReferenceSet.remove(subscriber);
                    }

                }
            }
        }
    }

    public static void main(String[] args) {
        HashMap<@Nullable Object, @Nullable Object> map = Maps.newHashMap();

        HashMap<@Nullable Object, @Nullable Object> map2 = Maps.newHashMap();

        map2.put("key","2");
        map.put("key",map2);

        ArrayList<HashMap<@Nullable Object, @Nullable Object>> maps = Lists.newArrayList(map, map2);

        for (HashMap<Object, Object> objectObjectHashMap : maps) {
            Object key = objectObjectHashMap.get("key");

            if ("2".equals(key)){
                objectObjectHashMap.put("key3",3);
            }

        }

        System.out.println(maps);


    }

}
