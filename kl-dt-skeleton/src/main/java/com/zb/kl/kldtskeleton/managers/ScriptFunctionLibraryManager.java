package com.zb.kl.kldtskeleton.managers;

import com.zb.kl.kldtmetadata.metadata.ScriptFunctionLibraryDefinition;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.kldtskeleton.parser.ScriptFunctionLibraryParser;
import com.zb.kl.kldtskeleton.skeleton.ScriptFunctionLibrary;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

/**
 *
 *
 *
 * @author wangxy
 * @since 2024-04-24
 */
public final class ScriptFunctionLibraryManager extends BaseManager<ScriptFunctionLibrary, ScriptFunctionLibraryDefinition> {

    private static final Logger LOG = LoggerFactory.getLogger(ScriptFunctionLibraryManager.class);

    private ScriptFunctionLibraryManager() {

        entityType = ModelType.FunctionLibrary;

        lookupAndInitAllBuiltinFuncLibs();
    }

    public static ScriptFunctionLibraryManager getInstance() {

        return Singleton.INSTANCE.getInstance();
    }

    @Override
    public ScriptFunctionLibrary fromDocument(ScriptFunctionLibraryDefinition definition) throws Exception {

        if (null == definition) {
            throw new Exception("Invalid document for create ScriptFunctionLibrary definition can't be null.");
        }

        return ScriptFunctionLibrary.fromDocument(definition);
    }

    private void lookupAndInitAllBuiltinFuncLibs() {

//    Map<String, ScriptFunctionLibraryDefinition> funcLibDefs =  ScriptFunctionLibraryParser.lookupAndParserSkeletons("com.zb.kl.kldtcommons", getClass().getClassLoader());
        //TODO
        Map<String, ScriptFunctionLibraryDefinition> funcLibDefs = ScriptFunctionLibraryParser.lookupAndParserSkeletons("com.zb.kl.functions", getClass().getClassLoader());

        if (null == funcLibDefs || funcLibDefs.isEmpty()) {

            LOG.warn("None built-in script function library loaded.");
            return;
        }

        for (Map.Entry<String, ScriptFunctionLibraryDefinition> define : funcLibDefs.entrySet()) {

            try {

                ScriptFunctionLibrary lib = fromDocument(define.getValue());

                lib.initializeEntity();

                createEntity(lib);

            } catch (Exception e) {

                LOG.error("Built-in script function library[" + define.getKey() + "] init failed.", e);
            }
        }
    }

    private enum Singleton {

        INSTANCE;

        private final ScriptFunctionLibraryManager singleton = new ScriptFunctionLibraryManager();

        public ScriptFunctionLibraryManager getInstance() {

            return singleton;
        }
    }

}
