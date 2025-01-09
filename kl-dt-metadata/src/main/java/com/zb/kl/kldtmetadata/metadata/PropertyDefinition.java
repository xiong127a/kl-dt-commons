package com.zb.kl.kldtmetadata.metadata;

import com.zb.kl.kldtmetadata.types.ISourceObject;
import com.zb.kl.kldtmetadata.types.OriginType;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class PropertyDefinition extends FieldDefinition implements ISourceObject {

    private Boolean isLocalOnly = false;
    private Boolean isPrivate = false;
    private Boolean isReadOnly = false;
    private Boolean isPersistent = false;
    private Boolean isLogged = false;
    private Boolean isEntityKey = false;

    private String sourceName;
    private String sourceType;
    private String sourceCode;

    public PropertyDefinition() {
        // constructor
    }

    @Override
    public String getSourceType() {
        return sourceType;
    }

    @Override
    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }

    @Override
    public String getSourceCode() {
        return sourceCode;
    }

    @Override
    public void setSourceCode(String sourceCode) {
        this.sourceCode = sourceCode;
    }

}



