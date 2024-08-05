package com.zb.kl.kldtskeleton.utils;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.zb.kl.kldtcommons.common.exceptions.CommonException;
import lombok.extern.slf4j.Slf4j;
import org.apache.ignite.Ignite;
import org.apache.ignite.IgniteCache;
import org.apache.ignite.cache.query.QueryCursor;
import org.apache.ignite.cache.query.ScanQuery;
import org.apache.ignite.lang.IgniteBiPredicate;
import org.springframework.stereotype.Service;

import javax.cache.Cache;
import java.util.Map;
import java.util.Set;

@Slf4j
@Service
public class IgniteCacheUtil {
    public static boolean delKey(String key) {
        stringCache.remove(key);

        return true;
    }

    public static boolean containKey(String key) {
        return stringCache.containsKey(key);
    }

    public static void delPrefix(String keyPrefix) {
        Set<String> keys = scanKeys(keyPrefix);

        for (String key : keys) {
            delKey(key);
        }
    }

    public static Set<String> scanKeys(String keyPrefix) {
        Set<String> result = Sets.newHashSet();

        IgniteBiPredicate<String, Object> igniteBiPredicate = (o, o2) -> o.startsWith(keyPrefix);

        try (QueryCursor<Cache.Entry<String, Object>> cursor = stringCache.query(new ScanQuery<>(igniteBiPredicate))) {
            cursor.forEach(stringStringEntry -> result.add(stringStringEntry.getKey()));
        }

        return result;
    }

    /**
     * String
     */
    private static IgniteCache<String, String> stringCache;

    public IgniteCacheUtil(Ignite ignite) {
        IgniteCacheUtil.stringCacheObjectValue = ignite.getOrCreateCache("engineCache");;
        IgniteCacheUtil.stringCache = ignite.getOrCreateCache("engineCache");
        IgniteCacheUtil.setCache = ignite.getOrCreateCache("engineCache");
        IgniteCacheUtil.hashMapIgniteCache = ignite.getOrCreateCache("engineCache");
    }

    public static void addValue(String key, String value) {
        stringCache.put(key, value);
    }

    public static String getString(String key) {
        return stringCache.get(key);
    }

    /**
     * set
     */
    private static IgniteCache<String, Set> setCache;

    public static <V> void addSetValue(String key, V value) {
        Set<V> set = setCache.getAndPutIfAbsent(key, Sets.newHashSet());

        if (null == set) {
            set = setCache.get(key);
        }

        set.add(value);
        setCache.put(key, set);
    }

    public static <V> Set<V> getSet(String key) {
        return setCache.get(key);
    }

    public static <V> boolean isMember(String key, V value) {
        if (!setCache.containsKey(key)) {
            return false;
        }

        Set<V> cacheSet = setCache.get(key);

        return cacheSet.contains(value);
    }

    public static <V> void delSetValue(String key, V value) {
        Set<V> cacheSet = setCache.get(key);

        if (!cacheSet.isEmpty()) {
            cacheSet.remove(value);
        }
    }

    /**
     * hash
     */
    private static IgniteCache<String, Map> hashMapIgniteCache;

    public static <K, V> void addHashValue(String key, K hashKey, V hashValue) {
        Map<K, V> map = hashMapIgniteCache.getAndPutIfAbsent(key, Maps.newHashMap());

        if (null == map) {
            map = hashMapIgniteCache.get(key);
        }

        map.put(hashKey, hashValue);
        hashMapIgniteCache.put(key, map);
    }

    public static <K, V> V getHashValue(String key, K hashKey) {
        Map<K, V> map = hashMapIgniteCache.get(key);

        if (null != map) {
            return map.get(hashKey);
        }

        return null;
    }

    public static <K, V> Map<K, V> getHashEntries(String key) {
        return hashMapIgniteCache.get(key);
    }

    public static <K, V> void put(String key, Map<K, V> map) {
        hashMapIgniteCache.putIfAbsent(key, map);
    }

    public static <K> boolean hasHashKey(String key, K hashKey) {
        if (!hashMapIgniteCache.containsKey(key)) {
            return false;
        }

        return hashMapIgniteCache.get(key).containsKey(hashKey);
    }

    public static <K, V> boolean hashDel(String key, K hashKey) {
        Map<K, V> map = hashMapIgniteCache.get(key);
        if (!map.containsKey(hashKey)) {
            log.error("Ignite cache don't contain key [{}] hashKey [{}]", key, hashKey);

            throw CommonException.error(String.format("Ignite cache don't contain key [%s] hashKey [%s]", key, hashKey));
        }

        map.remove(hashKey);

        hashMapIgniteCache.put(key, map);

        return true;
    }

    /**
     * primitive
     */
    private static IgniteCache<String, Object> stringCacheObjectValue;

    public static void addObjValue(String key, Object value) {
        stringCacheObjectValue.put(key, value);
    }

    public static Object getObjValue(String key) {
        return stringCacheObjectValue.get(key);
    }

}

