package com.zb.kl.kldskeleton.entity;

import com.zb.kl.kldskeleton.service.IEventProvider;
import com.zb.kl.kldmetadata.types.ModelType;
import lombok.Data;
import lombok.EqualsAndHashCode;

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

    public PublisherReference() {

    }

    public PublisherReference(String name, ModelType type, IEventProvider provider) {

        super(name, type);
        this.eventProvider = provider;
    }
}
