package com.zb.kl.kldtskeleton.utils;


import com.zb.kl.kldtmetadata.metadata.SubscriptionDefinition;

import java.util.Map;
import java.util.Set;

/**
 * @date 2024/8/7 10:11
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
public interface IgniteCacheAble {
    default boolean delKey(String key){
        return false;
    };

    default boolean containKey(String key){
        return false;
    };

    default void delPrefix(String keyPrefix){

    };

    default Set<String> scanKeys(String keyPrefix){
        return null;
    };

    default void addValue(String key, String value){

    };

    default String getString(String key){
        return null;
    };

    default <V> void addSet(String key, Set<V> value){

    };

    default <V> void addSetValue(String key, V value){

    };

    default <V> Set<V> getSet(String key){
        return null;
    };

    default <V> boolean isMember(String key, V value){
        return false;
    };

    default <V> void delSetValue(String key, V value){};

    default boolean containKey(String key, String hashKey){
        return false;
    };

    default <K, V> void addHashValue(String key, K hashKey, V hashValue){

    };

    default <K, V> V getHashValue(String key, K hashKey){
        return null;
    };

    default <K, V> Map<K, V> getHashEntries(String key){
        return null;
    };

    default <K, V> Set<K> getHashKeys(String key){
        return null;
    };

    default <K, V> void put(String key, Map<K, V> map){

    };

    default <K> boolean hasHashKey(String key, K hashKey){
        return false;
    };

    default <K, V> boolean hashDel(String key, K hashKey){
        return false;
    };

    default void addObjValue(String key, Object value){

    };

    default Object getObjValue(String key){
        return null;
    };


    // =============== 特殊方法 不适用其他业务 ==================

    default <K1> void addValue(String key, K1 key1, SubscriptionDefinition hashValue) {
    }

    default <K1,V> Set<V> getValue(String key) {
        return null;
    }

    default <K1> boolean delKey(String key, K1 key1) {
        return false;
    }

    default <K1, K2> void addValue(String key, K1 key1, K2 key2, SubscriptionDefinition hashValue) {
    }

    default <K1,K2,V> Set<V> getValue(String key, K1 key1) {
        return null;
    }

    default <K1, K2> boolean delKey(String key, K1 key1, K2 key2) {
        return false;
    }

    default Set<String> eventSubScanKeys(String keyPrefix){
        return null;
    };

    default Object eventSubGetObjValue(String key){
        return null;
    };
    // =============== 特殊方法 ==================
}
