package com.zb.kl.kldtskeleton.service;


import com.zb.kl.kldtmetadata.metadata.ScriptFunctionDefinition;

import java.util.List;
import java.util.Map;

/**
 *
 *
 * @author wangxy
 * @since 2024-04-25
 *
 */
public interface IScriptFunctionProvider {

    String getCode();

    List<String> getFunctionNames();

    Map<String, ScriptFunctionDefinition> getFunctionDefinitions();

    ScriptFunctionDefinition getFunctionDefinition(String funcName);

    Class<?> getClazz();
}
