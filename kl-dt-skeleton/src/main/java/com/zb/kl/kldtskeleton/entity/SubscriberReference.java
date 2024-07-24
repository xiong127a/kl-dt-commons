package com.zb.kl.kldtskeleton.entity;

import com.zb.kl.kldtskeleton.service.IEventObserver;
import com.zb.kl.kldtmetadata.types.ModelType;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;


/**
 * @date 2024/4/18 16:24
 * @author chenghuikang
 * @version 1.0
 * @description
 **/


@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Data
public class SubscriberReference extends EntityReference {
    private IEventObserver eventObserver;

    public SubscriberReference(String entityName, ModelType entityType, IEventObserver observer) {

        super(entityName, "", entityType);
        this.eventObserver = observer;
    }

    public SubscriberReference(IEventObserver observer) {

        this.eventObserver = observer;
    }
}
