package com.zb.kl.kldtmetadata.metadata;

import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.zb.kl.kldtmetadata.metadata.annotations.KLUnvalid;
import com.zb.kl.kldtmetadata.types.BaseObject;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.kldtmetadata.types.OriginType;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author demo2
 * @since 2019-09-10
 */
@EqualsAndHashCode(callSuper = true)
@Data
public abstract class BaseDefinition extends BaseObject implements Cloneable {

    /**
     * 代码片段
     */
    @KLUnvalid
    private String source;

    @KLUnvalid
    private String skeleton;

    private ModelType modelType = getModelType();
    private long lastModifiedTimestamp;
    private OriginType originType = getOriginType();
    @JsonIgnore
    @JSONField(serialize = false, deserialize = false)
    private transient ClassLoader classLoader;
    private String version;
    private String iconUrl;
    // 能力中心
    private String centre;

    public abstract ModelType getModelType();

    @Override
    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }

    protected void buildBase(final BaseDefinition model) {
        model.setId(this.getId());
        model.setCode(this.getCode());
        model.setOriginType(this.getOriginType());
        model.setName(this.getName());
        model.setDescription(this.getDescription());
        model.setLastModifiedTimestamp(lastModifiedTimestamp);
        model.setClassLoader(classLoader);
        model.setVersion(version);
        model.setIconUrl(iconUrl);
        model.setCentre(centre);
        model.setSource(source);
    }

    public String alias() {
        return String.format("%s::%s::%s", this.getId(), this.getCode(), this.getModelType().name());
    }


}
