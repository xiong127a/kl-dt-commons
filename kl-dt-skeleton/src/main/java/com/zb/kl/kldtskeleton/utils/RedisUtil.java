package com.zb.kl.kldtskeleton.utils;

import cn.hutool.core.collection.CollUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import org.springframework.data.redis.connection.stream.*;
import org.springframework.data.redis.core.*;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.stream.StreamReceiver;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;

/**
 * @date 2024/1/25 15:09
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Component
@Slf4j
public class RedisUtil {

    private static final StreamReceiver.StreamReceiverOptions<String, MapRecord<String, Object, Object>> receiverOptions =
            StreamReceiver.StreamReceiverOptions.builder()
                    .hashValueSerializer(RedisSerializationContext.SerializationPair.fromSerializer(new GenericJackson2JsonRedisSerializer(new ObjectMapper())))
                    .pollTimeout(Duration.ofSeconds(10))
                    .pollTimeout(Duration.ofMillis(100)).build();

    private static RedisTemplate<String, Object> redisTemplate;
    private static StreamReceiver<String, MapRecord<String, Object, Object>> streamReceiver;

    public RedisUtil(RedisTemplate<String, Object> redisTemplate) {
        RedisUtil.redisTemplate = redisTemplate;
        RedisUtil.streamReceiver = StreamReceiver.create((ReactiveRedisConnectionFactory) Objects.requireNonNull(redisTemplate.getConnectionFactory()), receiverOptions);
    }

    public static RedisTemplate<String, Object> getRedisTemplate() {
        return redisTemplate;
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

    public static StreamReceiver<String, MapRecord<String, Object, Object>> getStreamReceiver() {

        return streamReceiver;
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
            return (String) redisTemplate.opsForValue().get(key);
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

    /**
     * 删除hash表中的值
     *
     * @param key  键 不能为null
     * @param item 项 可以使多个 不能为null
     * @return 返回删除成功数量
     */
    public static Long hashDelete(String key, Object... item) {
        return redisTemplate.opsForHash().delete(key, item);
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

    public static boolean setDelete(String key, Object... values) {
        try {
            redisTemplate.opsForSet().remove(key, values);

            return true;
        } catch (Exception e) {
            log.error("delete key from redis error!");

            return false;
        }
    }

    /**
     * 从指定的消息队中读取消息
     *
     * @param queueName 队列名称
     * @return
     */
    public static List<MapRecord<String, Object, Object>> getStream(String queueName, String groupName) {
        try {

            //如果没有该队列,则返回空
            if (Boolean.FALSE.equals(redisTemplate.hasKey(queueName))) {
                return Lists.newArrayList();
            }

            StreamOperations<String, Object, Object> streamOperations = redisTemplate.opsForStream();

            long count = streamOperations.groups(queueName).stream().filter(new Predicate<StreamInfo.XInfoGroup>() {
                @Override
                public boolean test(StreamInfo.XInfoGroup xInfoGroup) {
                    return xInfoGroup.groupName().equals(groupName);
                }
            }).count();
            if (0 == count) {
                //没有该消费者就创建一个
                streamOperations.createGroup(queueName, groupName);
            }

            List<MapRecord<String, Object, Object>> mapRecordList = streamOperations.read(
                    Consumer.from(groupName, queueName),
                    StreamReadOptions.empty().count(10)
                            .autoAcknowledge(),
//                            .block(Duration.ofSeconds(2)),
                    StreamOffset.create(queueName, ReadOffset.lastConsumed()));

            //消费完后删除
            if (CollUtil.isNotEmpty(mapRecordList)) {
                for (MapRecord<String, Object, Object> mapRecord : mapRecordList) {
                    RecordId recordId = mapRecord.getId();
                    //删除消息entity
                    streamOperations.delete(queueName, recordId);
                    //手动确认消息,确认完后会删除
                    streamOperations.acknowledge(queueName, groupName, recordId);
                }
            }

            return mapRecordList;
        } catch (Exception e) {
            log.error("redis readMsg error !", e);

            return Lists.newArrayList();
        }
    }

    public static void addStream(String queueName, Map<String, Object> content) {
        redisTemplate.opsForStream().add(queueName, content);
    }

    /**
     * 添加list数据
     * leftPush key-value
     * return true 成功
     * return false 失败
     */
    public static boolean leftPush(String key, String value) {
        try {
            redisTemplate.opsForList().leftPush(key, value);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * range
     * return true 成功
     * return false 失败
     *
     * @return
     */
    public static List<Object> range(String key, long start, long end) {
        try {
            return redisTemplate.opsForList().range(key, start, end);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

}
