package com.zb.kl.kldtcommons.entity;

import com.zb.kl.kldtcommons.types.ModelType;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode
public class EntityReference {
    private ModelType entityType;
    private String entityName;


    public EntityReference() {
        this.entityName = "";
        this.entityType = ModelType.Unknown;
    }

    public EntityReference(String name, ModelType type) {
        this.entityName = name;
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
