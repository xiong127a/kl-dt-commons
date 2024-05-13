package com.zb.kl.kldtcommons.entity;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.zb.kl.kldtcommons.service.IEventChannel;
import com.zb.kl.kldtcommons.utils.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.data.redis.connection.stream.MapRecord;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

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

        Map<String, Object> map = JSON.parseObject(dtEventJson, new TypeReference<Map<String, Object>>() {
        });

        RedisUtil.addStream(dtEvent.getEventUid(false), map);
    }

    @Override
    public List<DtEvent> receiveEvent(String eventUid, String groupId) {
        List<MapRecord<String, Object, Object>> mapRecords = RedisUtil.getStream(eventUid, groupId);

        if (CollUtil.isNotEmpty(mapRecords)) {
            return mapRecords.stream().map(entries -> {
                JSONObject jsonObject = new JSONObject(entries.getValue());

                return DtEvent.deserialize(jsonObject.toString());
            }).collect(Collectors.toList());
        }

        return null;
    }


}
