package com.zb.kl.kldtcommons.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import com.zb.kl.kldtcommons.service.IEventObserver;
import com.zb.kl.kldtcommons.types.ModelType;


/**
 * @date 2024/4/18 16:24
 * @author chenghuikang
 * @version 1.0
 * @description
 **/


@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Data
public class SubscriberReference extends EntityReference{
    private IEventObserver eventObserver;

    public SubscriberReference(String entityName, ModelType entityType, IEventObserver observer) {

      super(entityName, entityType);
      this.eventObserver = observer;
    }

    public SubscriberReference(IEventObserver observer) {

      this.eventObserver = observer;
    }
}
