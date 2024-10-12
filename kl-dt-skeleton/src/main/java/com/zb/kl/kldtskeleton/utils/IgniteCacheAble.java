package com.zb.kl.kldtskeleton.utils;

import org.apache.ignite.Ignite;

import java.util.Map;
import java.util.Set;

/**
 * @date 2024/8/7 10:11
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
public interface IgniteCacheAble {
    boolean delKey(String key);

    boolean containKey(String key);

    void delPrefix(String keyPrefix);

    Set<String> scanKeys(String keyPrefix);

    void addValue(String key, String value);

    String getString(String key);

    <V> void addSet(String key, Set<V> value);

    <V> void addSetValue(String key, V value);

    <V> Set<V> getSet(String key);

    <V> boolean isMember(String key, V value);

    <V> void delSetValue(String key, V value);

    boolean containKey(String key, String hashKey);

    <K, V> void addHashValue(String key, K hashKey, V hashValue);

    <K, V> V getHashValue(String key, K hashKey);

    <K, V> Map<K, V> getHashEntries(String key);

    <K, V> Set<K> getHashKeys(String key);

    <K, V> void put(String key, Map<K, V> map);

    <K> boolean hasHashKey(String key, K hashKey);

    <K, V> boolean hashDel(String key, K hashKey);

    void addObjValue(String key, Object value);

    Object getObjValue(String key);
}
