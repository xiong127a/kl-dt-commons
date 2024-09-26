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
    String topic;
    Set<UUID> ips;
    Map<String, List<SubscriptionDefinition>> subscribedEventCodes;

    public EventTopic() {}

    public Set<UUID> getIps() {
        if(ips == null){
            ips = new LinkedHashSet<>();
        }
        return ips;
    }

    public void add(UUID uuid){
        Set<UUID> set = getIps();
        if(set.contains(uuid)){
            return;
        }
        set.add(uuid);
    }

    public Map<String, List<SubscriptionDefinition>> getSubscribedEventCodes() {
        if(subscribedEventCodes == null){
            subscribedEventCodes = new HashMap<>();
        }
        return subscribedEventCodes;
    }
}
