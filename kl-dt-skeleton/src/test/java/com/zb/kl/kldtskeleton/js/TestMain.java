package com.zb.kl.kldtskeleton.js;

import cn.hutool.core.io.FileUtil;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.data.filters.RangeFilter;
import com.zb.kl.kldtmetadata.types.data.queries.queryparam.QueryParam;
import com.zb.kl.kldtmetadata.types.data.queries.queryparam.QueryParamList;
import com.zb.kl.kldtskeleton.functions.QueryParamUtilsLibrary;
import com.zb.kl.kldtskeleton.handlers.adapters.JavaScriptWrapFactory;
import com.zb.kl.kldtskeleton.managers.ResourceManager;
import org.json.JSONObject;
import org.mozilla.javascript.Context;
import org.mozilla.javascript.Script;
import org.mozilla.javascript.Scriptable;
import org.mozilla.javascript.ScriptableObject;

import java.util.List;

/**
 * @Author: wyt
 * @CreateTime: 2024-08-14  14:59
 * @Description: TODO
 */
public class TestMain {

    private static final String SERVICE_IMPL_NAME = "DigitalTwinInitScriptService";

    private static JavaScriptWrapFactory wrapFactory = new JavaScriptWrapFactory();

    public static void main(String[] args) throws Exception {
        test2();
    }

    /**
     * BaseSkeleton createServiceHandler 原：com.zb.kl.handlers.JavaServiceHandler  改：com.zb.kl.kldtskeleton.js.JavaServiceHandler
     * @throws Exception
     */
    public static void test() throws Exception {

        ResourceManager resourceManager = ResourceManager.getInstance();
        resourceManager.getEntity("DataSetUtils").initializeEntity();

        String string = FileUtil.readString("C:\\Users\\1\\Desktop\\test.txt", "UTF-8");

        Mozilla mozilla = getScope();

        ScriptableObject.putProperty(mozilla.scope, "Resources",
                Context.javaToJS(resourceManager.getEntityCollection(), mozilla.scope));

        Script compiledScript = mozilla.context.compileString(string, SERVICE_IMPL_NAME, 1, null);

        /* execute script*/
        Object result = compiledScript.exec(mozilla.context, mozilla.scope);
        System.out.println(result);
    }

    public static void test2() throws Exception {
        Mozilla mozilla = getScope();
        QueryParam queryParam = QueryParamUtilsLibrary.createEqualQueryParam(mozilla.context, mozilla.scope, new Object[]{"name", "小红"}, null);
        System.out.println("createEqualQueryParam = "+queryParam.toJson());
//        queryParam = QueryParamUtilsLibrary.createNotEqualQueryParam(mozilla.context, mozilla.scope, new Object[]{"name", "小红"}, null);
//        System.out.println("createNotEqualQueryParam = "+queryParam.toJson());
        QueryParam queryParam1 = QueryParamUtilsLibrary.createGreaterThenQueryParam(mozilla.context, mozilla.scope, new Object[]{"age", 25}, null);
        System.out.println("createGreaterThenQueryParam = "+queryParam1.toJson());
//        queryParam = QueryParamUtilsLibrary.createLessThenQueryParam(mozilla.context, mozilla.scope, new Object[]{"age", 25}, null);
//        System.out.println("createLessThenQueryParam = "+queryParam.toJson());
//        queryParam = QueryParamUtilsLibrary.createGreaterEqualQueryParam(mozilla.context, mozilla.scope, new Object[]{"age", 30}, null);
//        System.out.println("createGreaterEqualQueryParam = "+queryParam.toJson());
//        queryParam = QueryParamUtilsLibrary.createLessEqualQueryParam(mozilla.context, mozilla.scope, new Object[]{"age", 30}, null);
//        System.out.println("createLessEqualQueryParam = "+queryParam.toJson());
//
//        queryParam = QueryParamUtilsLibrary.createBetweenQueryParam(mozilla.context, mozilla.scope, new Object[]{"age", 20, 30}, null);
//        System.out.println("createBetweenQueryParam = "+queryParam.toJson());
//        queryParam = QueryParamUtilsLibrary.createNotBetweenQueryParam(mozilla.context, mozilla.scope, new Object[]{"age", 20, 30}, null);
//        System.out.println("createBetweenQueryParam = "+queryParam.toJson());
//
//        queryParam = QueryParamUtilsLibrary.createInQueryParam(mozilla.context, mozilla.scope, new Object[]{"name", List.of("小红","小张","小李")}, null);
//        System.out.println("createInQueryParam = "+queryParam.toJson());
//        queryParam = QueryParamUtilsLibrary.createNotInQueryParam(mozilla.context, mozilla.scope, new Object[]{"name", List.of("小红","小张","小李")}, null);
//        System.out.println("createNotInQueryParam = "+queryParam.toJson());
//
//        queryParam = QueryParamUtilsLibrary.createLikeQueryParam(mozilla.context, mozilla.scope, new Object[]{"name", "%小%"}, null);
//        System.out.println("createLikeQueryParam = "+queryParam.toJson());
//        queryParam = QueryParamUtilsLibrary.createNotLikeQueryParam(mozilla.context, mozilla.scope, new Object[]{"name", "%小%"}, null);
//        System.out.println("createNotLikeQueryParam = "+queryParam.toJson());

        QueryParamList queryParamList = QueryParamUtilsLibrary.createQueryParamListWithAND();
        queryParamList.addQueryParam(queryParam).addQueryParam(queryParam1);
        System.out.println("createQueryParamListWithAND = "+queryParamList.toJson());

        queryParamList = QueryParamUtilsLibrary.createQueryParamListWithOR();
        queryParamList.addQueryParam(queryParam).addQueryParam(queryParam1);
        System.out.println("createQueryParamListWithOR = "+queryParamList.toJson());

        queryParam = QueryParamUtilsLibrary.createEmptyQueryParam();
        System.out.println("createEmptyQueryParam = "+queryParam.toJson());
    }

    public static Mozilla getScope() {
        Context context = Context.enter();
        context.setErrorReporter(JavaScriptErrorReporter.getInstance());
        context.setWrapFactory(wrapFactory);
        context.setOptimizationLevel(0);
        Scriptable scope = context.initStandardObjects();
        return new Mozilla(context, scope);
    }

    public record Mozilla(Context context, Scriptable scope){}

}

