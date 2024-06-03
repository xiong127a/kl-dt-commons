package com.zb.kl.kldtcommons.entity;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateTime;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.kldtcommons.common.utils.JSONUtilities;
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
import org.apache.commons.lang3.StringUtils;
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

        if (null != eventData) {
            try {
                jsonObject.put("eventData", eventData.toJSON());
            } catch (Exception e) {
                log.error("EventData toJson method error !", e);
            }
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
        DtEvent dtEvent = BeanUtil.copyProperties(eventContent, DtEvent.class, "eventData");

        Object eventDataObj = eventContent.get("eventData");
        if (null != eventDataObj) {

            String eventDataStr = (String) eventDataObj;
            if (StringUtils.isNotBlank(eventDataStr)) {

                JSONObject eventDataJson = JSONUtilities.readJSON(eventDataStr);
                try {
                    dtEvent.setEventData(DataSet.fromJSON(eventDataJson));
                } catch (Exception e) {
                    log.error("JSONObject create dtEvent error !", e);
                }
            }

        }

        return dtEvent;
    }

}
