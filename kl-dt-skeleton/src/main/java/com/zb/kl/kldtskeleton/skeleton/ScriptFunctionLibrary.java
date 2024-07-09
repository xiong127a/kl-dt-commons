package com.zb.kl.kldtskeleton.skeleton;

import com.zb.kl.kldtmetadata.metadata.ScriptFunctionDefinition;
import com.zb.kl.kldtmetadata.metadata.ScriptFunctionLibraryDefinition;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.kldtskeleton.service.IScriptFunctionProvider;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 *
 *
 *
 * @author wangxy
 * @since 2024-04-25
 */
public class ScriptFunctionLibrary extends BaseSkeleton implements IScriptFunctionProvider {

    private static final Logger LOG = LoggerFactory.getLogger(ScriptFunctionLibrary.class);

    private Map<String, ScriptFunctionDefinition> functs;
    private Class<?> clazz;
    private List<String> funcNames;

    public static ScriptFunctionLibrary fromDocument(ScriptFunctionLibraryDefinition define) {

        if (null == define) {

            return null;
        }

        ScriptFunctionLibrary lib = new ScriptFunctionLibrary();
        lib.setId(define.getCode());
        lib.setCode(define.getCode());
        lib.setDescription(define.getDescription());
        lib.setClass(define.getClazz());
        lib.setFuncts(define.getFunctions());

        return lib;
    }

    @Override
    public void initializeEntity() {

        if (null != functs && !functs.isEmpty()) {

            funcNames = new ArrayList<>(functs.keySet());
        }
    }

    @Override
    public void cleanupEntity() {

        functs.clear();
        funcNames.clear();

        functs = null;
        funcNames = null;
    }

    @Override
    public ModelType getModelType() {

        return ModelType.FunctionLibrary;
    }

    @Override
    public String getCode() {

        return super.getCode();
    }

    @Override
    public List<String> getFunctionNames() {

        return funcNames;
    }

    @Override
    public Map<String, ScriptFunctionDefinition> getFunctionDefinitions() {

        return functs;
    }

    @Override
    public ScriptFunctionDefinition getFunctionDefinition(String funcName) {

        if (StringUtils.isBlank(funcName)) {

            return null;
        }

        return functs.get(funcName);

    }

    private void setFuncts(List<ScriptFunctionDefinition> funcDefs) {

        if (null == funcDefs || funcDefs.isEmpty()) {

            return;
        }

        functs = funcDefs.stream().collect(Collectors.toMap(ScriptFunctionDefinition::getName, f -> f));
    }

    private void setClass(Class<?> clazz) {

        this.clazz = clazz;
    }

    public Class<?> getClazz() {

        return clazz;
    }

}
