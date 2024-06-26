package com.zb.kl.kldtcommons.service;

import java.util.List;
import java.util.Map;

import com.zb.kl.kldtcommons.metadata.ScriptFunctionDefinition;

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
