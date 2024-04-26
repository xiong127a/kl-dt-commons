package com.zb.kl.kldtcommons.managers;

import org.apache.commons.lang3.StringUtils;

import com.zb.kl.kldtcommons.metadata.ScriptFunctionLibraryDefinition;
import com.zb.kl.kldtcommons.skeleton.ScriptFunctionLibrary;

/**
 *
 *
 *
 * @author wangxy
 * @since 2024-04-24
 */
public final class ScriptFunctionLibraryManager extends BaseManager<ScriptFunctionLibrary, ScriptFunctionLibraryDefinition> {

  private enum Singleton {

    INSTANCE;

    private ScriptFunctionLibraryManager singleton = new ScriptFunctionLibraryManager();

    public ScriptFunctionLibraryManager getInstance() {

      return singleton;
    }
  }

  public static ScriptFunctionLibraryManager getInstance() {

    return Singleton.INSTANCE.getInstance();
  }

  @Override
  public ScriptFunctionLibrary fromDocument(ScriptFunctionLibraryDefinition definition) throws Exception{

    if (null == definition) {
      throw new Exception("Invalid document for create ScriptFunctionLibrary. definition can't be null.");
    }

    return ScriptFunctionLibrary.fromDocument(definition);
  }
  
}
