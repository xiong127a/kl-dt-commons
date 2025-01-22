package com.zb.kl.kldtmetadata.types;

import com.zb.kl.kldtcommons.utils.InstallationUtil;
import com.zb.kl.kldtmetadata.types.basictypes.BasicString;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;

import java.io.Serializable;
import java.time.LocalDateTime;

public abstract class BaseObject extends IdDefinition implements IBaseObject, ITimeObject, Serializable {

    private String code;
    private String name;
    private String description;

    private LocalDateTime createTime = InstallationUtil.getLastModified();
    private LocalDateTime updateTime = InstallationUtil.getLastModified();

    public BaseObject() {
        this.name = "";
        this.code = "";
        this.description = "";
    }

    public BaseObject(String code) {
        this.code = code;
    }

    public BaseObject(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public BaseObject(String code, String name, String description) {
        this.code = code;
        this.name = name;
        this.description = description;
    }

    public BaseObject(String id, String code, String name, String description) {
        setId(id);
        this.code = code;
        this.name = name;
        this.description = description;
    }

    @Override
    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    @Override
    public LocalDateTime getCreateTime() {
        return createTime;
    }

    @Override
    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }

    @Override
    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    @Override
    public String getCode() {
        return code;
    }

    @Override
    public void setCode(String code) {
        this.code = code;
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

    public KVCollection toKVCollection() {
        KVCollection values = new KVCollection();
        values.put("code", new BasicString(this.getCode()));
        values.put("name", new BasicString(this.getName()));
        values.put("description", new BasicString(this.getDescription()));
        return values;
    }

}

