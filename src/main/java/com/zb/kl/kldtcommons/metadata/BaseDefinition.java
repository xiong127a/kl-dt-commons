package com.zb.kl.kldtcommons.metadata;

import com.zb.kl.kldtcommons.types.ModelType;
import com.zb.kl.kldtcommons.types.OriginType;
import lombok.Data;

/**
 * @author demo2
 * @since 2019-09-10
 */
@Data
public abstract class BaseDefinition implements Cloneable {

    protected String id;

    protected String code;

    protected String name;

    protected String description;

    protected String skeleton;

    protected ModelType modelType = getModelType();

    protected OriginType originType = getOriginType();

    private long lastModifiedTimestamp;

    private ClassLoader classLoader;

    public abstract ModelType getModelType();

    private String version;

    private String iconUrl;

    @Override
    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }

    protected void buildBase(final BaseDefinition model) {
        model.setId(id);
        model.setCode(code);
        model.setName(name);
        model.setDescription(description);
        model.setLastModifiedTimestamp(lastModifiedTimestamp);
        model.setClassLoader(classLoader);
        model.setVersion(version);
        model.setIconUrl(iconUrl);
    }
}
