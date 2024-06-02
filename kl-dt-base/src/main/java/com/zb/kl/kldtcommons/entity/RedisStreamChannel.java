package com.zb.kl.kldtcommons.entity;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.zb.kl.kldtcommons.service.IEventChannel;
import com.zb.kl.kldtcommons.utils.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.stream.*;
import reactor.core.publisher.Flux;

import java.util.Map;

/**
 * @date 2024/4/18 16:15
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Slf4j
public class RedisStreamChannel implements IEventChannel {
    @Override
    public void sendEventToChannel(DtEvent dtEvent) throws Exception {
        String dtEventJson = dtEvent.serialize();

        Map<String, Object> map = JSON.parseObject(dtEventJson, new TypeReference<>() {
        });

//        Map<String, Object> map = new HashMap<>();
//        map.put("abilityId", dtEvent.getAbilityId());
//        map.put("eventName", dtEvent.getEventName());
//        map.put("sourceEntity", dtEvent.getSourceEntity());
//        map.put("sourceType", dtEvent.getSourceType().name());
//        map.put("eventTime", dtEvent.getEventTime());
//        map.put("eventData", dtEvent.getEventData().toJSON());

        RedisUtil.addStream(dtEvent.getEventUid(false), map);
    }

    @Override
    public void subscribeEvent(String eventUid, String groupId, EventConsumer<String, String, Map<Object, Object>> consumer) {
        if (!checkConsumerGroupExists(eventUid, groupId)) {
            createConsumerGroup(eventUid, groupId);
        }

        Flux<MapRecord<String, Object, Object>> recordFlux = RedisUtil.getStreamReceiver()
                .receiveAutoAck(Consumer.from(groupId, "consumer"), StreamOffset.create(eventUid, ReadOffset.lastConsumed()));

        recordFlux.subscribe(message -> {

            consumer.apply(eventUid, groupId, message.getValue());

//            consumer.apply(message.);
            /*message.forEach(entry -> {

            });*/

        });

    }

   /* @Override
    public List<DtEvent> receiveEvent(String eventUid, String groupId) {
        List<MapRecord<String, Object, Object>> mapRecords = RedisUtil.getStream(eventUid, groupId);

        if (CollUtil.isNotEmpty(mapRecords)) {
            return mapRecords.stream().map(entries -> {
                JSONObject jsonObject = new JSONObject(entries.getValue());

                return DtEvent.deserialize(jsonObject.toString());
            }).collect(Collectors.toList());
        }

        return null;
    }*/

    private boolean checkConsumerGroupExists(String streamKey, String groupName) {
        // 使用 RedisTemplate 来检查消费者组是否存在
        if (!RedisUtil.hasKey(streamKey)) {
            RedisUtil.getRedisTemplate().opsForStream().createGroup(streamKey, "example-group");

            return false;
        }

        return RedisUtil.getRedisTemplate().opsForStream().groups(streamKey).stream().anyMatch(xInfoGroup -> groupName.equals(xInfoGroup.groupName()));
    }

    private void createConsumerGroup(String streamKey, String groupName) {
        RedisUtil.getRedisTemplate().opsForStream().createGroup(streamKey, groupName);
    }
}