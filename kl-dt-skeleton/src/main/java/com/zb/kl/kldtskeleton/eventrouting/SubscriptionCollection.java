package com.zb.kl.kldtskeleton.eventrouting;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @date 2024/4/18 16:25
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
public class SubscriptionCollection extends ConcurrentHashMap<String, Set<SubscriberReference>> {
}
