package com.zb.kl.kldtskeleton.js;

import cn.hutool.core.io.FileUtil;
import com.zb.kl.kldtmetadata.types.data.queries.queryparam.QueryParam;
import com.zb.kl.kldtmetadata.types.data.queries.queryparam.QueryParamList;
import com.zb.kl.kldtmetadata.types.data.sorters.GenericSorter;
import com.zb.kl.kldtmetadata.types.data.sorters.SortCollection;
import com.zb.kl.kldtskeleton.functions.QueryParamUtilsLibrary;
import com.zb.kl.kldtskeleton.managers.ResourceManager;
import org.mozilla.javascript.Context;
import org.mozilla.javascript.Script;
import org.mozilla.javascript.Scriptable;
import org.mozilla.javascript.ScriptableObject;

import java.util.ArrayList;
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
        test3();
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

    public static QueryParamList test2() throws Exception {
        Mozilla mozilla = getScope();
        QueryParam queryParam = QueryParamUtilsLibrary.createEqualQueryParam(mozilla.context, mozilla.scope, new Object[]{"name", "小红"}, null);
        System.out.println("createEqualQueryParam = "+queryParam.toJson());
//        queryParam = QueryParamUtilsLibrary.createNotEqualQueryParam(mozilla.context, mozilla.scope, new Object[]{"name", "小红"}, null);
//        System.out.println("createNotEqualQueryParam = "+queryParam.toJson());
        QueryParam queryParam1 = QueryParamUtilsLibrary.createGreaterThenQueryParam(mozilla.context, mozilla.scope, new Object[]{"age", 25}, null);
        System.out.println("createGreaterThenQueryParam = "+queryParam1.toJson());

        QueryParam queryParam2 = QueryParamUtilsLibrary.createGreaterThenQueryParam(mozilla.context, mozilla.scope, new Object[]{"height", 175}, null);
        System.out.println("createGreaterThenQueryParam = "+queryParam2.toJson());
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

        QueryParamList queryParamList = QueryParamUtilsLibrary.createQueryParamListWithAND(mozilla.context, mozilla.scope, new Object[]{}, null);

        QueryParamList query1 = QueryParamUtilsLibrary.createQueryParamListWithOR(mozilla.context, mozilla.scope, new Object[]{}, null);
        query1.addQueryParam(queryParam).addQueryParam(queryParam1);

        queryParamList.addQueryParam(queryParam2);
        queryParamList.addQueryParam(query1);
//        System.out.println("createQueryParamListWithAND = "+queryParamList.toJson());

        GenericSorter genericSorter = new GenericSorter("age", true);
        GenericSorter genericSorter1 = new GenericSorter("name", true);
        SortCollection sortCollection = new SortCollection();
        sortCollection.addSort(genericSorter).addSort(genericSorter1);
        queryParamList.addSorter(sortCollection);
        System.out.println(queryParamList.toJson());
        return queryParamList;
    }

    private static List<String> funcNames = new ArrayList<>(){
        {
            add("createEqualQueryParam");
            add("createGreaterThenQueryParam");
            add("createQueryParamListWithAND");
            add("createQueryParamListWithOR");

            add("createSortCollection");
            add("createGenericSorter");
        }
    };

    public static void test3() throws Exception {
        Mozilla mozilla = getScope();
        // 设置一个字符串属性
        ScriptableObject.putProperty(mozilla.scope, "name", "Alice");
        // 设置一个数字属性
        ScriptableObject.putProperty(mozilla.scope, "age", 30);
        // 打印属性
        System.out.println(Context.toString(mozilla.scope.get("name", mozilla.scope))); // 输出: Alice
        System.out.println(Context.toString(mozilla.scope.get("age", mozilla.scope)));  // 输出: 30

        QueryParamList paramList = test2();
        // 将 Java 对象转换为 JavaScript 对象
        Object jsEntity = Context.javaToJS(paramList, mozilla.scope);
        // 将 JavaScript 对象放入作用域
        ScriptableObject.putProperty(mozilla.scope, "paramList", jsEntity);

        //============================= 执行 JavaScript 代码来获取 QueryParamList对象filter===========================
//        // 执行 JavaScript 代码来获取 id
//        String jsCode = "paramList.filter;";
//        Object result = mozilla.context.evaluateString(mozilla.scope, jsCode, "script", 1, null);
//        // 将 JavaScript 的结果转换回 Java 字符串
//        IFilter iFilter = (IFilter) Context.jsToJava(result, IFilter.class);

        //============================= 执行JavaScript 代码 QueryParamList对象 addQueryParam方法
        String jsCode = """
                // createEqualQueryParam(field: STRING, value: STRING):JSON
                var eqHongQuery = createEqualQueryParam("name", "小红");
                // createGreaterThenQueryParam(field: STRING, value: STRING):JSON
                var gtAgeQuery = createGreaterThenQueryParam("age", 25);
                // createGreaterThenQueryParam(field: STRING, value: STRING):JSON
                var gtHeightQuery = createGreaterThenQueryParam("height", 175);
                                
                var andList = createQueryParamListWithAND();
                var orList = createQueryParamListWithOR();
                orList.addQueryParam(eqHongQuery).addQueryParam(gtAgeQuery);
                andList.addQueryParam(gtHeightQuery);
                andList.addQueryParam(orList);
                
                var sortColl = createSortCollection();
                var sort1 = createGenericSorter("age", true);
                var sort2 = createGenericSorter("name", true);
                sortColl.addSort(sort1).addSort(sort2);
                andList.addSorter(sortColl);
                andList;
                """;
        Class clazz = Class.forName("com.zb.kl.kldtskeleton.functions.QueryParamUtilsLibrary");
        ScriptableObject expandedScope = (ScriptableObject) mozilla.scope;
        // 定义对象的函数属性，需要提供函数名称、函数所在的类以及访问标志
        expandedScope.defineFunctionProperties(funcNames.toArray(new String[0]), clazz, 2);
        Object result =  mozilla.context.evaluateString(mozilla.scope, jsCode, "script", 1, null);
        QueryParamList p = (QueryParamList) Context.jsToJava(result, QueryParamList.class);

//        String id = Context.toString(result);
        System.out.println("The ID is: " + p.toJson());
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

