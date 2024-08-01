package com.zb.kl.kldtskeleton.utils;

import lombok.RequiredArgsConstructor;
import org.apache.ignite.Ignite;
import org.apache.ignite.IgniteCache;

/**
 * @date 2024/7/31 16:03
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
@RequiredArgsConstructor
public class IgniteQueueUtil {
    private static Ignite ignite;

    public IgniteQueueUtil(Ignite ignite) {
        this.ignite = ignite;
    }

    public static void addMsgToQueue(String cacheName){
//        CacheConfiguration<String, String> cacheCfg = new CacheConfiguration<>(streamCacheName);

        IgniteCache<String, Object> createCache = ignite.getOrCreateCache(cacheName);


    }
}
