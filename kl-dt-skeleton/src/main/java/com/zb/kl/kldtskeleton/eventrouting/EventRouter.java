package com.zb.kl.kldtskeleton.eventrouting;

import cn.hutool.core.collection.CollUtil;
import com.google.common.collect.Sets;
import com.zb.kl.kldtcommons.common.exceptions.CommonException;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtmetadata.metadata.SubscriptionDefinition;
import com.zb.kl.kldtskeleton.entity.DtEvent;
import com.zb.kl.kldtskeleton.service.IEventChannel;
import com.zb.kl.kldtskeleton.service.IEventObserver;
import com.zb.kl.kldtskeleton.skeleton.AspectModel;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;

import java.util.HashSet;
import java.util.Map;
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
    private static IEventChannel iEventChannel = null;
    PlatformSubscriptionCollection platformSubscriptionCollection = new PlatformSubscriptionCollection();

    private EventRouter() {
    }

    //ThreadPoolExecutor workerPool = ThreadPoolUtil.createThreadPool();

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

    public void sendEvent(PublisherReference publisher, DtEvent dtEvent) {
        try {
            iEventChannel.sendEventToChannel(dtEvent);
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

    public void subscribe(PublisherReference publisher, SubscriberReference subscriber, String eventUid) throws StatusCodeException {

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

        iEventChannel.subscribeEvent(subscriber, eventUid, groupId, (eventID, groupID, msg) -> {
            try {
                DtEvent event = DtEvent.deserialize(msg);
                eventObserver.processEvent(event);
                //dispatchEvent(event);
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

        for (Map.Entry<Long, AbilityCenterSubscriptionCollection> abilityCenterSubscriptionCollectionEntry : platformSubscriptionCollection.entrySet()) {

            Long abilityCodeLong = abilityCenterSubscriptionCollectionEntry.getKey();
            AbilityCenterSubscriptionCollection abilityCenterSubscriptionCollection = abilityCenterSubscriptionCollectionEntry.getValue();

            for (Map.Entry<PublisherReference, SubscriptionCollection> publisherReferenceSubscriptionCollectionEntry : abilityCenterSubscriptionCollection.entrySet()) {

                PublisherReference publisherReference = publisherReferenceSubscriptionCollectionEntry.getKey();
                SubscriptionCollection subscriptionCollection = publisherReferenceSubscriptionCollectionEntry.getValue();

                for (Map.Entry<String, Set<SubscriberReference>> subscriberReferencesEntry : subscriptionCollection.entrySet()) {

                    String eventUid = subscriberReferencesEntry.getKey();
                    Set<SubscriberReference> subscriberReferences = subscriberReferencesEntry.getValue();

                    for (SubscriberReference subscriberReference : subscriberReferences) {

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

        for (SubscriptionDefinition subscriptionDefinition : aspect.getSubscriptionDefinitions().values()) {
            String eventUid = subscriptionDefinition.generateEventUid(aspect.getDigitalSystemID());
            String groupId = getGroupId(aspect, eventUid);
            GROUP_SET.remove(groupId + aspect.getDigitalTwin().getProcessCode());
        }
    }
}
