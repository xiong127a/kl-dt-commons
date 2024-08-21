package com.zb.kl.kldtskeleton.entity;

import com.zb.kl.kldtmetadata.types.ModelType;

import java.io.Serializable;
import java.util.Objects;


public class EntityReference implements Serializable{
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EntityReference that = (EntityReference) o;
        return entityType.name().equals(that.entityType.name()) && Objects.equals(entityName, that.entityName) && Objects.equals(entityCode, that.entityCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(entityType.name(), entityName, entityCode);
    }
}
