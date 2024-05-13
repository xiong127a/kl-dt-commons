package com.zb.kl.kldtcommons.parser.managers;

import com.zb.kl.kldtcommons.metadata.ScriptFunctionLibraryDefinition;
import com.zb.kl.kldtcommons.parser.ScriptFunctionLibraryParser;

/**
 * 函数库管理器
 *
 * @author qianyue
 * @since 2024-04-26
 */
public class InternalScriptFunctionLibraryManager extends InternalModelManager<String, ScriptFunctionLibraryDefinition> {

    private static InternalScriptFunctionLibraryManager singleton;

    public static InternalScriptFunctionLibraryManager getInstance(String packagePath) throws Exception {
        if (singleton == null) {
            synchronized (InternalScriptFunctionLibraryManager.class) {
                if (singleton == null) {
                    singleton = new InternalScriptFunctionLibraryManager();
                    singleton.putAll(ScriptFunctionLibraryParser.lookupAndParserSkeletons(packagePath, InternalScriptFunctionLibraryManager.class.getClassLoader()));
                }
            }
        }
        return singleton;
    }

    public static InternalScriptFunctionLibraryManager getInstance() throws Exception {
        return getInstance("com.zb.kl.kldtcommons");
    }
}
