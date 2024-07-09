package com.zb.kl.kldtmetadata.metadata;

import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class PropertyDefinition extends FieldDefinition {

    private Boolean isLocalOnly = false;
    private Boolean isPrivate = false;
    private Boolean isReadOnly = false;
    private Boolean isPersistent = false;
    private Boolean isLogged = false;
    private Boolean isEntityKey = false;

    private String sourceName;
    private String sourceType;

    public PropertyDefinition() {
        // constructor
    }
}



