package com.zb.kl.kldtcommons.metadata;

import com.zb.kl.kldtcommons.metadata.BaseDefinition;
import com.zb.kl.kldtcommons.types.ModelType;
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
