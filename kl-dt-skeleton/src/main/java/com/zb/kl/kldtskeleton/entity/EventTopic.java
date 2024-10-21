package com.zb.kl.kldtskeleton.entity;

import com.zb.kl.kldtmetadata.metadata.SubscriptionDefinition;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.util.*;

/**
 * @Author: wyt
 * @CreateTime: 2024-09-23  17:28
 * @Description: TODO
 */
@Setter
@Getter
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EventTopic implements Serializable {
    // key: memberCode value: list of subscriptions
    Map<String, List<SubscriptionDefinition>> subscribedEventCodes;
    // 该事件全部订阅者
    List<SubscriptionDefinition> allSubscriptions;

    public Map<String, List<SubscriptionDefinition>> getSubscribedEventCodes() {
        if(subscribedEventCodes == null){
            subscribedEventCodes = new LinkedHashMap<>();
        }
        return subscribedEventCodes;
    }
    public List<SubscriptionDefinition> getAllSubscriptions() {
        if(allSubscriptions == null){
            allSubscriptions = new LinkedList<>();
        }
        return allSubscriptions;
    }
}
