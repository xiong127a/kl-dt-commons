package com.zb.kl.kldtskeleton.parser;

import com.zb.kl.kldtmetadata.metadata.FieldDefinition;
import com.zb.kl.kldtmetadata.metadata.ScriptFunctionDefinition;
import com.zb.kl.kldtmetadata.metadata.ScriptFunctionLibraryDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLScriptFunction;
import com.zb.kl.kldtmetadata.metadata.annotations.KLScriptFunctionLibrary;
import com.zb.kl.kldtmetadata.metadata.annotations.KLScriptFunctionParameter;
import com.zb.kl.kldtmetadata.metadata.annotations.KLScriptFunctionResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.reflections.Reflections;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.*;

/**
 *
 * @author wangxy
 * @since 2024-04-25
 *
 */
@Slf4j
public final class ScriptFunctionLibraryParser {

    private ScriptFunctionLibraryParser() {
    }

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

        if (null == skeleton) {

            return null;
        }

        KLScriptFunctionLibrary libAnnt = skeleton.getAnnotation(KLScriptFunctionLibrary.class);
        if (null == libAnnt) {

            return null;
        }

        ScriptFunctionLibraryDefinition def = new ScriptFunctionLibraryDefinition();
        def.setName(libAnnt.name());
        def.setCode(libAnnt.name());
        def.setId(libAnnt.name());
        def.setDescription(libAnnt.description());
        def.setClazz(skeleton);

        Method[] skeletonMethods = skeleton.getMethods();
        if (null == skeletonMethods || skeletonMethods.length <= 0) {

            log.warn("None script function found in ScriptFunctionLibrary[{}]->[{}].", def.getName(), skeleton.getName());
            return def;
        }

        List<ScriptFunctionDefinition> funcDefs = new ArrayList<>();
        def.setFunctions(funcDefs);
        for (Method m : skeletonMethods) {

            KLScriptFunction funcAnnt = m.getAnnotation(KLScriptFunction.class);
            if (null == funcAnnt) {

                continue;
            }

            /*check the modifiers*/
            int mModifiers = m.getModifiers();
            if ((!Modifier.isStatic(mModifiers)) || !Modifier.isPublic(mModifiers)) {

                log.warn("Script function found in [{}]->[{}]: The script function declaration requires it to be static and public, but this function does not meet the requirements.", def.getName(), skeleton.getName());
                continue;
            }

            /*Fill function base info*/
            ScriptFunctionDefinition funcDef = new ScriptFunctionDefinition();
            funcDef.setCode(m.getName());
            funcDef.setName(m.getName());
            funcDef.setDescription(funcAnnt.description());

            /*Fill function parameters definition*/
            KLScriptFunctionParameter[] paramAnnts = funcAnnt.parameters();
            if (null != paramAnnts && paramAnnts.length > 0) {

                List<FieldDefinition> parameters = new ArrayList<>(paramAnnts.length);
                funcDef.setParameters(parameters);
                for (KLScriptFunctionParameter paramAnnt : paramAnnts) {

                    FieldDefinition paramDef = new FieldDefinition(
                            paramAnnt.name(),
                            paramAnnt.description(),
                            paramAnnt.dataType());

                    parameters.add(paramDef);
                }
            }

            /*Fill result definition*/
            KLScriptFunctionResult resultAnnt = funcAnnt.result();
            if (null == resultAnnt) {

                log.warn("Script function found in [{}:{}]->[{}]: but this function does not declaration the result definition.",
                        def.getName(), m.getName(), skeleton.getName());
                continue;
            }

            FieldDefinition resultDef = new FieldDefinition("result",
                    resultAnnt.description(), resultAnnt.dataType());
            funcDef.setResult(resultDef);

            funcDefs.add(funcDef);
        }

        /*Check for at least one script function*/
        if (null == funcDefs || funcDefs.isEmpty()) {

            log.warn("None script function found in [{}]->[{}], will be ignore this Library.",
                    def.getName(), skeleton.getName());

            return null;
        }

        return def;
    }

    public static Map<String, ScriptFunctionLibraryDefinition> lookupAndParserSkeletons(
            String packageDir, ClassLoader clazzLoader) {

        if (null == packageDir) {

            return null;
        }

        if (null == clazzLoader) {

            clazzLoader = ScriptFunctionLibraryParser.class.getClassLoader();
        }

        Reflections reflections = new Reflections(clazzLoader, packageDir);
        Set<Class<?>> funcSkeletons = reflections.getTypesAnnotatedWith(
                KLScriptFunctionLibrary.class, true);

        if (null == funcSkeletons || funcSkeletons.isEmpty()) {

            log.warn("None script function library skeleton found.");
            return null;
        }

        Map<String, ScriptFunctionLibraryDefinition> defs = new HashMap<>();
        for (Class<?> skeleton : funcSkeletons) {

            ScriptFunctionLibraryDefinition funcLibDef = parserSkeleton(skeleton);
            if (null == funcLibDef) {

                continue;
            }

            defs.put(funcLibDef.getName(), funcLibDef);
        }

        return defs;
    }


}
