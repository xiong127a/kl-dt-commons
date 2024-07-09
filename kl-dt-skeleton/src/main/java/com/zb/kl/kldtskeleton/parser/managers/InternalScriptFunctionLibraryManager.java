package com.zb.kl.kldtskeleton.parser.managers;

import com.zb.kl.kldtmetadata.metadata.ScriptFunctionLibraryDefinition;
import com.zb.kl.kldtskeleton.parser.ScriptFunctionLibraryParser;

/**
 * 函数库管理器
 *
 * @author qianyue
 * @since 2024-04-26
 */
public class InternalScriptFunctionLibraryManager extends InternalModelManager<String, ScriptFunctionLibraryDefinition> {

    private static InternalScriptFunctionLibraryManager singleton;

    public static synchronized InternalScriptFunctionLibraryManager getInstance(String packagePath) throws Exception {
        if (singleton == null) {
            singleton = new InternalScriptFunctionLibraryManager();
            singleton.putAll(ScriptFunctionLibraryParser.lookupAndParserSkeletons(packagePath, InternalScriptFunctionLibraryManager.class.getClassLoader()));
        }
        return singleton;
    }

    public static InternalScriptFunctionLibraryManager getInstance() throws Exception {
        //todo
//        return getInstance("com.zb.kl.kldtcommons");
        return getInstance("com.zb.kl.kldtskeleton");
    }
}
