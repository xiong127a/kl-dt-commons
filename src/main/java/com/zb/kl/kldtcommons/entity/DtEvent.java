package com.zb.kl.kldtcommons.entity;

import cn.hutool.core.date.DateTime;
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

/**
 * @date 2024/4/18 16:10
 * @author chenghuikang
 * @version 1.0
 * @description
 **/


@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class DtEvent {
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
        return null;
    }

    /**
     * 反序列化dtEvent对象
     *
     * @param eventContent
     * @return
     */
    public static DtEvent deserialize(String eventContent) {
        return null;
    }

}
