package com.zb.kl.kldtskeleton.entity;

import com.zb.kl.kldtmetadata.types.ModelType;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode
public class EntityReference {
    private ModelType entityType;
    private String entityName;
    private String entityCode;


    public EntityReference() {
        this.entityName = "";
        this.entityType = ModelType.Unknown;
    }

    public EntityReference(String name, String entityCode, ModelType type) {
        this.entityName = name;
        this.entityCode = entityCode;
        this.entityType = type;
    }

    public String getName() {
        return this.entityName;
    }

    public void setName(String name) {
        this.entityName = name;
    }

    public ModelType getType() {
        return this.entityType;
    }

    public void setType(ModelType type) {
        this.entityType = type;
    }

}
