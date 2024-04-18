package com.zb.kl.kldtcommons.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * @date 2024/1/25 15:09
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Component
@Slf4j
public class RedisUtil {
    private static RedisTemplate<String, Object> redisTemplate;

    public RedisUtil(RedisTemplate<String, Object> redisTemplate) {
        RedisUtil.redisTemplate = redisTemplate;
    }

    /***************************************String********************************************start**/

    /**
     * 添加 value
     * @param key
     * @param value
     * @return
     */
    public static boolean addValue(String key, Object value) {
        try {
            redisTemplate.opsForValue().set(key, value);
            return true;
        } catch (Exception e) {
            log.error("Failed to add value to redis!", e);
            return false;
        }
    }

    /**
     * 添加 value
     * @param key
     * @param value
     * @param time
     * @param timeUnit
     * @return
     */
    public static boolean addValue(String key, Object value, long time, TimeUnit timeUnit) {
        try {
            redisTemplate.opsForValue().set(key, value, time, timeUnit);
            return true;
        } catch (Exception e) {
            log.error("Failed to add value to redis!", e);
            return false;
        }
    }

    /**
     * 添加 value
     * @param key
     * @param value
     * @param duration
     * @return
     */
    public static boolean addValue(String key, Object value, Duration duration) {
        try {
            redisTemplate.opsForValue().set(key, value, duration);
            return true;
        } catch (Exception e) {
            log.error("Failed to add value to redis!", e);
            return false;
        }
    }

    /**
     * 获取 value
     * @param key
     * @return
     */
    public static String getValue(String key) {
        try {
            return (String)redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            log.error("Failed to get value from redis!", e);
            return null;
        }
    }

    /***************************************String********************************************end**/

    /***************************************Set********************************************start**/

    /**
     * Add given values to set at key.
     *
     * @param key
     * @param value
     * @return
     */
    public static boolean addSetValues(String key, Object... value) {
        try {
            redisTemplate.opsForSet().add(key, value);

            return true;
        } catch (Exception e) {
            log.error("Add value to set error!");

            return false;
        }
    }

    /**
     * Remove given values from set at key and return the number of removed elements.
     *
     * @param key
     * @param value
     * @return
     */
    public static boolean removeSetValues(String key, Object... value) {
        try {
            redisTemplate.opsForSet().remove(key, value);

            return true;
        } catch (Exception e) {
            log.error("Remove value from set error!");

            return false;
        }
    }

    /**
     * Check if set at key contains value.
     *
     * @param key
     * @param value
     * @return
     */
    public static boolean isMember(String key, Object value) {
        return Boolean.TRUE.equals(redisTemplate.opsForSet().isMember(key, value));
    }

    /***************************************Set********************************************end**/

    /***************************************Hash********************************************start**/

    /**
     * 添加 hash value
     * @param key
     * @param hashKey
     * @param value
     * @return
     */
    public static boolean addHashValue(String key, Object hashKey, Object value) {
        try {
            redisTemplate.opsForHash().put(key, hashKey, value);
            return true;
        } catch (Exception e) {
            log.error("Failed to add hash-value to redis!", e);
            return false;
        }
    }

    /**
     * 批量添加 hash value
     * @param key
     * @param map
     * @return
     */
    public static boolean addAllHashValue(String key, Map<String, ?> map) {
        try {
            redisTemplate.opsForHash().putAll(key, map);
            return true;
        } catch (Exception e) {
            log.error("Failed to add all hash-value to redis!", e);
            return false;
        }
    }

    /**
     * 查看是否包含 hash key
     * @param key
     * @param hashKey
     * @return
     */
    public static boolean hasHashKey(String key, Object hashKey) {
        try {
            return redisTemplate.opsForHash().hasKey(key, hashKey);
        } catch (Exception e) {
            log.error("Failed to has hash-key from redis!", e);
            return false;
        }
    }

    /**
     * 获取 hash value
     * @param key
     * @param hashKey
     * @return
     */
    public static Object getHashValue(String key, Object hashKey) {
        try {
            return redisTemplate.opsForHash().get(key, hashKey);
        } catch (Exception e) {
            log.error("Failed to get hash-value from redis!", e);
            return null;
        }
    }

    /**
     * 获取 hash entries
     * @param key
     * @return
     */
    public static Map<Object, Object> getHashEntries(String key) {
        try {
            return redisTemplate.opsForHash().entries(key);
        } catch (Exception e) {
            log.error("Failed to get hash-entries from redis!", e);
            return new HashMap<>();
        }
    }

    /***************************************Hash********************************************end**/

    /**
     * 是否包含 key
     * @param key
     * @return
     */
    public static boolean hasKey(String key) {
        try {
            return Boolean.TRUE.equals(redisTemplate.hasKey(key));
        } catch (Exception e) {
            log.error("Failed to judge contain key!", e);
            return false;
        }
    }

    /**
     * 根据前缀批量删除
     */
    public static void delPrefix(String prefix) {
        Set<String> keys = scan(prefix + "*");
        redisTemplate.delete(keys);
    }

    public static boolean delete(String key) {
        try {
            redisTemplate.delete(key);

            return true;
        } catch (Exception e) {
            log.error("delete key from redis error!");

            return false;
        }
    }

    /**
     * scan模糊查询
     * @param pattern
     * @return
     */
    public static Set<String> scan(String pattern) {
        Set<String> keys = new HashSet<>();
        Cursor<byte[]> cursor = null;
        try {
            cursor = (Cursor) redisTemplate.execute((RedisCallback) redisConnection -> redisConnection.scan(ScanOptions.scanOptions().match(pattern).count(10000).build()));
            if (cursor == null) {
                return Collections.emptySet();
            }
            while (cursor.hasNext()) {
                keys.add(new String(cursor.next()));
            }
        } catch (Exception e) {

        } finally {
            if (cursor != null) {
                try {
                    cursor.close();
                } catch (Exception e) {
                    //....
                }
            }
        }
        return keys;
    }

}
