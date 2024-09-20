package com.zb.kl.kldtskeleton.eventrouting;

import com.zb.kl.kldtskeleton.entity.EntityReference;
import com.zb.kl.kldtskeleton.service.IEventProvider;
import com.zb.kl.kldtmetadata.types.ModelType;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * @date 2024/4/18 16:21
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@EqualsAndHashCode(callSuper = true)
@Data
public class PublisherReference extends EntityReference {
    @Serial
    private static final long serialVersionUID = 188854616731613268L;

    private IEventProvider eventProvider;

    public PublisherReference() {

    }

    public PublisherReference(String name, String sourceEntityCode, ModelType type, IEventProvider provider) {
        super(name, sourceEntityCode, type);
        this.eventProvider = provider;
    }
}
