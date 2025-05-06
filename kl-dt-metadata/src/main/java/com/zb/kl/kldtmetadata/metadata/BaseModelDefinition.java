package com.zb.kl.kldtmetadata.metadata;

import com.zb.kl.kldtmetadata.metadata.annotations.KLUnvalid;
import com.zb.kl.kldtmetadata.types.LLMType;
import com.zb.kl.kldtmetadata.types.ModelType;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

/**
 * 数字模型定义
 *
 * @author qianyue
 * @since 2024-01-09
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BaseModelDefinition extends BaseDefinition {

    protected String category;

    private LLMType llmType = LLMType.NOTHING;

    private List<PropertyDefinition> properties = new ArrayList<>();

    private List<ServiceDefinition> services = new ArrayList<>();

    private List<ServiceImplementationDefinition> serviceImplementations = new ArrayList<>();

    private EntityReferencesDefinition entityReferences = new EntityReferencesDefinition();

    @KLUnvalid
    private List<SubscriptionDefinition> subscriptions = new ArrayList<>();

    @KLUnvalid
    private List<EventDefinition> events = new ArrayList<>();

    @Override
    public ModelType getModelType() {
        return null;
    }

}
