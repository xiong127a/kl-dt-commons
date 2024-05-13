
package com.zb.kl.kldtcommons.types;

import com.zb.kl.kldtcommons.metadata.IdDefinition;
import com.zb.kl.kldtcommons.types.basictypes.BasicString;
import com.zb.kl.kldtcommons.types.collections.KVCollection;

import java.io.Serializable;

public abstract class BaseObject extends IdDefinition implements IBaseObject, Serializable {

    private String name;
    private String showName;
    private String description;

    public BaseObject() {
        this.name = "";
        this.description = "";
    }

    public BaseObject(String name) {
        this.name = name;
    }

    public BaseObject(String name, String description) {
        this.name = name;
        this.description = description;
    }

    /**
     * Get name of the object
     *
     * @return object name
     */
    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public void setName(String value) {
        this.name = value;
    }

    /**
     * Get description of the object
     *
     * @return object description
     */
    @Override
    public String getDescription() {
        return this.description;
    }

    @Override
    public void setDescription(String value) {
        this.description = value;
    }

    public String getShowName() {
        return showName;
    }

    public void setShowName(String showName) {
        this.showName = showName;
    }

    public KVCollection toKVCollection() {
        KVCollection values = new KVCollection();
        values.put("name", new BasicString(this.getName()));
        values.put("description", new BasicString(this.getDescription()));
        return values;
    }

}

