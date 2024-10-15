package com.zb.kl.kldtskeleton.eventrouting;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.google.common.collect.Lists;
import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.kldtskeleton.entity.EntityReference;
import com.zb.kl.kldtskeleton.service.IEventObserver;
import com.zb.kl.kldtskeleton.skeleton.AspectModel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.Serial;
import java.util.List;
import java.util.Objects;
import java.util.Set;


/**
 * @date 2024/4/18 16:24
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Slf4j
@NoArgsConstructor
@Data
public class SubscriberReference extends EntityReference {
    @Serial
    private static final long serialVersionUID = 7714933711897809339L;
    private IEventObserver eventObserver;
    private Set<String> eventNames;

    public SubscriberReference(String entityName, ModelType entityType, IEventObserver observer) {

        super(entityName, "", entityType);
        this.eventObserver = observer;
    }

    //The same model may subscribe to different events in the same digital system
    public String generateSubscriberId(String eventCode) throws StatusCodeException {
        if (eventObserver instanceof AspectModel aspect) {
            return StrUtil.join("#",
//                    aspect.getDigitalTwin().getAbilityCode(),
                    Constant.DEFAULT_ABILITY_CENTER_CODE,
                    aspect.getDigitalTwin().getCode(), aspect.getDigitalTwinPropertyName(), eventCode);
        } else {
            log.error("SubscriberReference generateSubscriberId error. IEventObserver not belong to DigitalTwin");

            throw StatusCodeException.error(StatusCode.E_INTERNAL_ERROR, "SubscriberReference generateSubscriberId error. IEventObserver not belong to DigitalTwin");
        }
    }

    public List<String> generateSubscriberIds() throws StatusCodeException {
        List<String> result = Lists.newArrayList();
        if (CollUtil.isNotEmpty(eventNames)) {

            for (String eventName : eventNames) {
                result.add(generateSubscriberId(eventName));
            }
        }

        return result;

    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        SubscriberReference that = (SubscriberReference) o;
        return Objects.equals(eventObserver, that.eventObserver);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), eventObserver);
    }
}
