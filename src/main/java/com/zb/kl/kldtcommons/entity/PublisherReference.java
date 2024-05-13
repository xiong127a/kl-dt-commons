package com.zb.kl.kldtcommons.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import com.zb.kl.kldtcommons.digital_system.definition.DigitalSystem;
import com.zb.kl.kldtcommons.digital_system.definition.DigitalSystemConnParam;
import com.zb.kl.kldtcommons.service.IEventProvider;
import com.zb.kl.kldtcommons.types.ModelType;

/**
 * @date 2024/4/18 16:21
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@EqualsAndHashCode(callSuper = true)
@Data
public class PublisherReference extends EntityReference {

    private IEventProvider eventProvider;

    public PublisherReference(){

    }

    public PublisherReference(String name, ModelType type, IEventProvider provider) {

      super(name, type);
      this.eventProvider = provider;
    }
}
