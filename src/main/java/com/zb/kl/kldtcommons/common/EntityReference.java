package com.zb.kl.kldtcommons.common;

import com.zb.kl.kldtcommons.types.ModelType;

public class EntityReference {
    private ModelType _type;
    private String _name;


    public EntityReference() {
        this._name = "";
        this._type = ModelType.Unknown;
    }

    public EntityReference(String name, ModelType type) {
        this._name = name;
        this._type = type;
    }

    public String getName() {
        return this._name;
    }

    public void setName(String name) {
        this._name = name;
    }

    public ModelType getType() {
        return this._type;
    }

    public void setType(ModelType type) {
        this._type = type;
    }

}
