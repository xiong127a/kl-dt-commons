package com.zb.kl.kldtmetadata.metadata;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 *
 *
 *
 * @author gxc
 * @since 2024-02-01
 */
@Data
public class ScriptFunctionDefinition implements Serializable {

    private String code;

    private String name;

    private String description;

    private List<FieldDefinition> parameters;

    private FieldDefinition result;

}
