package com.zb.kl.kldtmetadata.metadata;

import com.zb.kl.kldtmetadata.types.IOriginObject;
import com.zb.kl.kldtmetadata.types.OriginType;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class PropertyDefinition extends FieldDefinition implements IOriginObject {

    private Boolean isLocalOnly = false;
    private Boolean isPrivate = false;
    private Boolean isReadOnly = false;
    private Boolean isPersistent = false;
    private Boolean isLogged = false;
    private Boolean isEntityKey = false;

    private String sourceName;
    private String sourceType;

    private OriginType originType;
    private String originCode;

    public PropertyDefinition() {
        // constructor
    }

    @Override
    public OriginType getOriginType() {
        return originType;
    }

    @Override
    public void setOriginType(OriginType originType) {
        this.originType = originType;
    }

    @Override
    public String getOriginCode() {
        return originCode;
    }

    @Override
    public void setOriginCode(String originCode) {
        this.originCode = originCode;
    }
}



