package com.zb.kl.kldmetadata.metadata;

import com.zb.kl.kldmetadata.types.ModelType;
import lombok.Data;

import java.util.List;

/**
 *
 *
 *
 * @author gxc
 * @since 2024-02-01
 */
@Data
public class ScriptFunctionLibraryDefinition extends BaseDefinition {

    private Class<?> clazz;

    private List<ScriptFunctionDefinition> functions;

    @Override
    public ModelType getModelType() {
        return ModelType.FunctionLibrary;
    }

}
