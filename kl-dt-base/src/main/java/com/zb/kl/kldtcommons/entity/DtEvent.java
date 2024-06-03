package com.zb.kl.kldtcommons.entity;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.date.DateTime;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.kldtcommons.utils.EventIDUtils;
import com.zb.kl.kldtcommons.common.utils.JSONUtilities;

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

import java.util.Map;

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
    public static DtEvent deserialize(Map<Object, Object> eventContent) {

        DtEventBuilder eventBuilder = DtEvent.builder()
                .abilityId((String) eventContent.getOrDefault("abilityId", null))
                .eventName(Convert.toStr(eventContent.getOrDefault("eventName",null)))
                .sourceEntity(Convert.toStr(eventContent.getOrDefault("sourceEntity",null)))
                .sourceType(eventContent.containsKey("sourceType") ? OBJECT_MAPPER.convertValue(eventContent.get("sourceType"), ModelType.class) : null)
                .eventTime(eventContent.containsKey("eventTime") ? OBJECT_MAPPER.convertValue(eventContent.get("eventTime"), DateTime.class) : null);

        try {
            if (eventContent.containsKey("eventData")) {

                JSONObject eventData = JSONUtilities.readJSON((String) eventContent.get("eventData"));

                DataSet dataSet = DataSet.fromJSON(eventData);
                eventBuilder.eventData(dataSet);
            }

        } catch (Exception e) {
            log.error("DataSet fromJSON error !", e);
        }

        return eventBuilder.build();
    }

}
