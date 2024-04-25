package com.zb.kl.kldtcommons.parser;

import java.util.Map;

import org.apache.commons.lang3.StringUtils;

import com.zb.kl.kldtcommons.metadata.ScriptFunctionLibraryDefinition;
/**
 *
 * @author wangxy
 * @since 2024-04-25
 *
 */
public final class ScriptFunctionLibraryParser {

  public static ScriptFunctionLibraryDefinition parserSkeleton(String clazzName) throws Exception {

    if (StringUtils.isBlank(clazzName)) {

      return null;
    }

    return parserSkeleton(clazzName, ScriptFunctionLibraryParser.class.getClassLoader());
  }

  public static ScriptFunctionLibraryDefinition parserSkeleton(String clazzName, ClassLoader clazzLoader) throws Exception {

    if (StringUtils.isBlank(clazzName)) {

      return null;
    }

    if (null == clazzLoader) {

      clazzLoader = ScriptFunctionLibraryParser.class.getClassLoader();
    }

    Class<?> skeleton = Class.forName(clazzName, true, clazzLoader);

    return parserSkeleton(skeleton);
  }

  public static ScriptFunctionLibraryDefinition parserSkeleton(Class<?> skeleton) {


    return null;


  }

  public static Map<String, ScriptFunctionLibraryDefinition> lookupAndParserSkeletons(String packageDir, ClassLoader clazzLoader) throws Exception {


    return null;

  }







}
