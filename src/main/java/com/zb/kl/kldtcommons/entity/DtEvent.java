package com.zb.kl.kldtcommons.entity;

import cn.hutool.core.date.DateTime;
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
    KVCollection getPayload() {
        return null;
    }

    /**
     * 获取事件id abilityId + sourceType + sourceEntity + eventName
     *
     * @return
     */
    String getEventUid() {
        return abilityId != null ? abilityId + "_" : "" + sourceType + "_" + sourceEntity + "_" + eventName;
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
