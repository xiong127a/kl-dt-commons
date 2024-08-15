package com.zb.kl.kldtskeleton.js;

import cn.hutool.core.io.FileUtil;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtskeleton.handlers.adapters.JavaScriptWrapFactory;
import com.zb.kl.kldtskeleton.managers.ResourceManager;
import com.zb.kl.kldtskeleton.js.JavaScriptErrorReporter;
import org.json.JSONObject;
import org.mozilla.javascript.Context;
import org.mozilla.javascript.Script;
import org.mozilla.javascript.Scriptable;
import org.mozilla.javascript.ScriptableObject;

/**
 * @Author: wyt
 * @CreateTime: 2024-08-14  14:59
 * @Description: TODO
 */
public class TestMain {

    private static final String SERVICE_IMPL_NAME = "DigitalTwinInitScriptService";

    private static JavaScriptWrapFactory wrapFactory = new JavaScriptWrapFactory();

    public static void main(String[] args) throws Exception {
        test();
    }

    public static void dataSet() throws Exception {
        String json = "{\"code\":\"name\",\"name\":\"name\",\"description\":\"\",\"dataType\":\"STRING\"}";
        JSONObject jsonObject = new JSONObject(json);
        DataSet dataSet = new DataSet();
        dataSet.addField(jsonObject);

        json = "{\"code\":\"age\",\"name\":\"age\",\"description\":\"\",\"dataType\":\"INT\"}";
        jsonObject = new JSONObject(json);
        dataSet.addField(jsonObject);

        json = "{\"code\":\"height\",\"name\":\"height\",\"description\":\"\",\"dataType\":\"INT\"}";
        jsonObject = new JSONObject(json);
        dataSet.addField(jsonObject);

        String value = "{\"name\":\"小王\",\"age\":18,\"height\":170}";
        JSONObject valueJson = new JSONObject(value);
        dataSet.addRow(valueJson);
        System.out.println(dataSet.toJSON());
    }

    /**
     * BaseSkeleton createServiceHandler 原：com.zb.kl.handlers.JavaServiceHandler  改：com.zb.kl.kldtskeleton.js.JavaServiceHandler
     * @throws Exception
     */
    public static void test() throws Exception {

        ResourceManager resourceManager = ResourceManager.getInstance();
        resourceManager.getEntityById("DataSetUtils").initializeEntity();

        String string = FileUtil.readString("C:\\Users\\1\\Desktop\\test.txt", "UTF-8");
        Context context = Context.enter();
        context.setErrorReporter(JavaScriptErrorReporter.getInstance());
        context.setWrapFactory(wrapFactory);
        context.setOptimizationLevel(0);
        Scriptable scope = context.initStandardObjects();

        ScriptableObject.putProperty(scope, "Resources",
                Context.javaToJS(resourceManager.getEntityCollection(), scope));

        Script compiledScript = context.compileString(string, SERVICE_IMPL_NAME, 1, null);

        /* execute script*/
        Object result = compiledScript.exec(context, scope);
        Object resultVar = scope.get("result", scope);
        System.out.println(result+", "+resultVar);
    }

}

