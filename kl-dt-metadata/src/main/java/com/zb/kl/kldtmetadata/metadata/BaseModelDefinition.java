package com.zb.kl.kldtmetadata.metadata;

import com.zb.kl.kldtmetadata.metadata.annotations.KLUnvalid;
import com.zb.kl.kldtmetadata.types.ModelType;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 数字模型定义
 *
 * @author qianyue
 * @since 2024-01-09
 */
@Data
public class BaseModelDefinition extends BaseDefinition {

//  private Long entity_id;
//
//  private String className;
//
//  private String implementedShapes;
//
//  private String baseTemplate;
//
//  private String owner;
//
//  private Boolean isSystem;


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
