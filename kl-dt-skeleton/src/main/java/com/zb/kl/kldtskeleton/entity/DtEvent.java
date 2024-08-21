package com.zb.kl.kldtskeleton.entity;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateTime;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.kldtmetadata.types.basictypes.BasicDataSet;
import com.zb.kl.kldtmetadata.types.basictypes.BasicString;
import com.zb.kl.kldtmetadata.types.basictypes.BasicTimestamp;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtmetadata.utils.EventIDUtils;
import com.zb.kl.kldtmetadata.utils.JSONUtilities;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONObject;

import java.io.Serializable;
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
public class DtEvent implements Serializable {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final String EVENT_DATA = "eventData";

    String abilityId;

    String eventName;

    String sourceCode;

    String sourceEntityCode;

    ModelType sourceType;

    DateTime eventTime;

    DataSet eventData;

    /**
     * 反序列化dtEvent对象
     *
     * @param eventContent
     * @return
     */
    public static DtEvent deserialize(Map<Object, Object> eventContent) {
        DtEvent dtEvent = BeanUtil.copyProperties(eventContent, DtEvent.class, EVENT_DATA);

        Object eventDataObj = eventContent.get(EVENT_DATA);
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

    /**
     * 获取调用订阅服务参数
     *
     * @return
     */
    public KVCollection getPayload() {

        KVCollection payload = new KVCollection();
        payload.put("eventName", new BasicString(eventName));
        payload.put("eventTime", new BasicTimestamp(eventTime.getTime()));
        payload.put("entityName", new BasicString(sourceEntityCode));
        payload.put("entityType", new BasicString(sourceType.name()));
        payload.put(EVENT_DATA, new BasicDataSet(eventData));

        return payload;
    }

    /**
     * 获取事件id abilityId + sourceType + sourceEntity + eventName
     *
     * @return
     */
    public String getEventUid(boolean hasAbilityId) throws Exception {

        if (hasAbilityId) {

            return EventIDUtils.generateEventUid(abilityId, sourceType, sourceCode, sourceEntityCode, eventName);
        }

        return EventIDUtils.generateEventUid(null, sourceType, sourceCode, sourceEntityCode, eventName);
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
        jsonObject.put("sourceEntity", sourceCode);
        jsonObject.put("sourceEntityCode", sourceEntityCode);
        jsonObject.put("sourceType", sourceType);
        jsonObject.put("eventTime", eventTime);

        if (null != eventData) {
            try {
                jsonObject.put(EVENT_DATA, eventData.toJSON());
            } catch (Exception e) {
                log.error("EventData toJson method error !", e);
            }
        }

        return jsonObject.toString();
    }

}
