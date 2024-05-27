package com.zb.kl.kldtcommons.entity;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.util.ObjUtil;
import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.kldtcommons.utils.EventIDUtils;

import com.zb.kl.kldtcommons.types.basictypes.BasicString;
import com.zb.kl.kldtcommons.types.basictypes.BasicDataSet;
import com.zb.kl.kldtcommons.types.basictypes.BasicTimestamp;
import com.zb.kl.kldtcommons.types.DataSet;
import com.zb.kl.kldtcommons.types.ModelType;
import com.zb.kl.kldtcommons.types.collections.KVCollection;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;

/**
 * @date 2024/4/18 16:10
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Slf4j
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class DtEvent {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final String EVENT_DATA = "eventData";

    String abilityId;

    String eventName;

    String sourceEntity;

    ModelType sourceType;

    DateTime eventTime;

    DataSet eventData;

    /**
     * 获取调用订阅服务参数
     *
     * @return
     */
    public KVCollection getPayload() {

        KVCollection payload = new KVCollection();
        payload.put("eventName", new BasicString(eventName));
        payload.put("eventTime", new BasicTimestamp(eventTime.getTime()));
        payload.put("entityName", new BasicString(sourceEntity));
        payload.put("entityType", new BasicString(sourceType.name()));
        payload.put("eventData", new BasicDataSet(eventData));

        return payload;
    }

    /**
     * 获取事件id abilityId + sourceType + sourceEntity + eventName
     *
     * @return
     */
    public String getEventUid(boolean hasAbilityId) throws Exception {

        if (hasAbilityId) {

            return EventIDUtils.generateEventUid(abilityId, sourceType, sourceEntity, eventName);
        }

        return EventIDUtils.generateEventUid(null, sourceType, sourceEntity, eventName);
    }

    /**
     * 序列化dtEvent对象
     *
     * @return
     */
    public String serialize() {
        JSONObject jsonObject = new JSONObject();

        jsonObject.put("abilityId", abilityId);
        jsonObject.put("eventName", eventName);
        jsonObject.put("sourceEntity", sourceEntity);
        jsonObject.put("sourceType", sourceType);
        jsonObject.put("eventTime", eventTime);

        try {
            jsonObject.put("eventData", eventData.toJSON());
        } catch (Exception e) {
            log.error("EventData toJson method error !", e);
        }

        return jsonObject.toString();
    }

    /**
     * 反序列化dtEvent对象
     *
     * @param eventContent
     * @return
     */
    public static DtEvent deserialize(String eventContent) {
        JSONObject jsonObject = new JSONObject(eventContent);

        DtEventBuilder eventBuilder = DtEvent.builder()
                .abilityId(jsonObject.has("abilityId") ? jsonObject.getString("abilityId") : null)
                .eventName(jsonObject.has("eventName") ? jsonObject.getString("eventName") : null)
                .sourceEntity(jsonObject.has("sourceEntity") ? jsonObject.getString("sourceEntity") : null)
                .sourceType(jsonObject.has("sourceType") ? OBJECT_MAPPER.convertValue(jsonObject.get("sourceType"), ModelType.class) : null)
                .eventTime(jsonObject.has("eventTime") ? OBJECT_MAPPER.convertValue(jsonObject.get("eventTime"), DateTime.class) : null);

        try {
            if (jsonObject.has(EVENT_DATA)) {
                DataSet dataSet = DataSet.fromJSON((org.json.JSONObject) jsonObject.get("eventData"));

                eventBuilder.eventData(dataSet);
            }
        } catch (Exception e) {
            log.error("DataSet fromJSON error !", e);
        }

        return eventBuilder.build();
    }

}
