package com.zb.kl.kldtcommons.skeleton;

import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;

import com.zb.kl.kldtcommons.skeleton.ScriptFunctionLibrary;
import com.zb.kl.kldtcommons.metadata.ScriptFunctionDefinition;
import com.zb.kl.kldtcommons.metadata.ScriptFunctionLibraryDefinition;
import com.zb.kl.kldtcommons.types.ModelType;
import com.zb.kl.kldtcommons.service.IScriptFunctionProvider;

/**
 *
 *
 *
 * @author wangxy
 * @since 2024-04-25
 */
public class ScriptFunctionLibrary extends BaseSkeleton implements IScriptFunctionProvider {

  private Map<String, ScriptFunctionDefinition> functs;
  private Class<?> clazz;

  @Override
  public void initializeEntity() {

  }

  @Override
  public void cleanupEntity() {


  }


  @Override
  public ModelType getModelType() {

    return ModelType.FunctionLibrary;
  }

  @Override
  public String getName() {

    return super.getName();
  }

  @Override
  public List<String> getFunctionNames() {

    return null;
  }

  @Override
  public Map<String, ScriptFunctionDefinition> getFunctionDefinitions(){

    return functs;
  }

  @Override
  public ScriptFunctionDefinition getFunctionDefinition(String funcName) {

    if (StringUtils.isBlank(funcName)) {

      return null;
    }

    return functs.get(funcName);

  }

  public static ScriptFunctionLibrary fromDocument(ScriptFunctionLibraryDefinition definition) {



    return null;

  }

  public Class<?> getClazz() {

    return clazz;
  }

}
