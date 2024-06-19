package com.zb.kl.kldtcommons.metadata;

import com.zb.kl.kldtcommons.metadata.*;
import com.zb.kl.kldtcommons.metadata.annotations.KLUnvalid;
import com.zb.kl.kldtcommons.types.ModelType;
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

    @Override
    public ModelType getModelType() {
        return null;
    }

}
