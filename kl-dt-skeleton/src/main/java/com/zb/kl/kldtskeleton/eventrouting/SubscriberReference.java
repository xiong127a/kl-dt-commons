package com.zb.kl.kldtskeleton.eventrouting;

import cn.hutool.core.util.StrUtil;
import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.kldtskeleton.entity.EntityReference;
import com.zb.kl.kldtskeleton.service.IEventObserver;
import com.zb.kl.kldtskeleton.skeleton.AspectModel;
import com.zb.kl.kldtskeleton.skeleton.DigitalTwin;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;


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
    private IEventObserver eventObserver;

    public SubscriberReference(String entityName, ModelType entityType, IEventObserver observer) {

        super(entityName, "", entityType);
        this.eventObserver = observer;
    }

    public String generateSubscriberId() throws StatusCodeException {
        if (eventObserver instanceof AspectModel aspect) {
            DigitalTwin digitalTwin = aspect.getDigitalTwin();

            return StrUtil.join("#", digitalTwin.getAbilityCode(),  digitalTwin.getProcessCode(), digitalTwin.getCode(), aspect.getDigitalTwinPropertyName());
        } else {
            log.error("SubscriberReference generateSubscriberId error. IEventObserver not belong to AspectModel");

            throw StatusCodeException.error(StatusCode.E_INTERNAL_ERROR, "SubscriberReference generateSubscriberId error. IEventObserver not belong to AspectModel");
        }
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
