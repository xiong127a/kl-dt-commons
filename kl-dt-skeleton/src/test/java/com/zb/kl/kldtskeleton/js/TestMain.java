package com.zb.kl.kldtskeleton.js;

import cn.hutool.core.io.FileUtil;
import cn.hutool.json.JSONUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntity;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.data.filters.IFilter;
import com.zb.kl.kldtmetadata.types.data.queries.queryparam.QueryParam;
import com.zb.kl.kldtmetadata.types.data.queries.queryparam.QueryParamList;
import com.zb.kl.kldtmetadata.types.data.sorters.GenericSorter;
import com.zb.kl.kldtmetadata.types.data.sorters.SortCollection;
import com.zb.kl.kldtskeleton.functions.QueryParamUtilsLibrary;
import com.zb.kl.kldtskeleton.managers.ResourceManager;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.json.JSONObject;
import org.mozilla.javascript.Context;
import org.mozilla.javascript.Script;
import org.mozilla.javascript.Scriptable;
import org.mozilla.javascript.ScriptableObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @Author: wyt
 * @CreateTime: 2024-08-14  14:59
 * @Description: TODO
 */
public class TestMain {

    private static final String SERVICE_IMPL_NAME = "DigitalTwinInitScriptService";

    private static JavaScriptWrapFactory wrapFactory = new JavaScriptWrapFactory();

    public static void main(String[] args) throws Exception {
        test6();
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
        queryParam = QueryParamUtilsLibrary.createLikeQueryParam(mozilla.context, mozilla.scope, new Object[]{"name", "%小%"}, null);
        System.out.println("createLikeQueryParam = "+queryParam.toJson());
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
        String aa = "{\"filterPropCodes\": \"PROP_yinyong\",\t\"filters\": [{\"fieldName\": \"Attr_speed\",\"type\": \"GT\",\"value\": 23,\"caseSensitive\" : false},{\"fieldName\": \"Attr_444\",\"values\": [\"4444\"],\"type\": \"IN\",\"inclusive\": true,\"caseSensitive\" : false}],\"type\": \"AND\"}";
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


    ObjectMapper objectMapper = new ObjectMapper();
    public static void test4() throws Exception {

        String json = """
                {"6a33ddf3-687f-4e7f-bf52-4e0edca7b829":{"id":"6a33ddf3-687f-4e7f-bf52-4e0edca7b829","entityCode":"ENTITY_xuesheng_2_1","entityName":"学生-2-1","twinId":"a2c8d521d473471ba2aece630b8e9845","twinCode":"DT_organization","twinName":"组织","entityDataId":"DT_organization","abilityCode":"12416551122720","description":"","organizationId":"6d33c7df-9e19-41c9-ba8e-806877adc297","entityType":1,"generateType":2,"organizationCode":"ENTITY_banji_2","lineagesPath":"/DigitalTwin/DT_organization/","createTime":1744882567941,"updateTime":1744882567941},"858cae89-9972-4b25-bcc2-fd8e195b4748":{"id":"858cae89-9972-4b25-bcc2-fd8e195b4748","entityCode":"ENTITY_bianji","entityName":"班级","twinId":"a2c8d521d473471ba2aece630b8e9845","twinCode":"DT_organization","twinName":"组织","entityDataId":"DT_organization","abilityCode":"12416551122720","description":"","organizationId":"879028dd-bc98-43dc-b6ed-29690af4ce5b","entityType":1,"generateType":2,"organizationCode":"ENTITY_school1","lineagesPath":"/DigitalTwin/DT_organization/","createTime":1744882415491,"updateTime":1744882415491},"c239f63c-7514-419d-a925-cd7a9414d247":{"id":"c239f63c-7514-419d-a925-cd7a9414d247","entityCode":"ENTITY_xuesheng_1_1","entityName":"学生-1-1","twinId":"a2c8d521d473471ba2aece630b8e9845","twinCode":"DT_organization","twinName":"组织","entityDataId":"DT_organization","abilityCode":"12416551122720","description":"","organizationId":"c35aec48-f14a-4d8a-b511-05e7d38890c9","entityType":1,"generateType":2,"organizationCode":"ENTITY_banji_1","lineagesPath":"/DigitalTwin/DT_organization/","createTime":1744882519289,"updateTime":1744882519289},"6d33c7df-9e19-41c9-ba8e-806877adc297":{"id":"6d33c7df-9e19-41c9-ba8e-806877adc297","entityCode":"ENTITY_banji_2","entityName":"班级-2","twinId":"a2c8d521d473471ba2aece630b8e9845","twinCode":"DT_organization","twinName":"组织","entityDataId":"DT_organization","abilityCode":"12416551122720","description":"","organizationId":"858cae89-9972-4b25-bcc2-fd8e195b4748","entityType":1,"generateType":2,"organizationCode":"ENTITY_bianji","lineagesPath":"/DigitalTwin/DT_organization/","createTime":1744882472189,"updateTime":1744882472189},"c35aec48-f14a-4d8a-b511-05e7d38890c9":{"id":"c35aec48-f14a-4d8a-b511-05e7d38890c9","entityCode":"ENTITY_banji_1","entityName":"班级-1","twinId":"a2c8d521d473471ba2aece630b8e9845","twinCode":"DT_organization","twinName":"组织","entityDataId":"DT_organization","abilityCode":"12416551122720","description":"","organizationId":"858cae89-9972-4b25-bcc2-fd8e195b4748","entityType":1,"generateType":2,"organizationCode":"ENTITY_bianji","lineagesPath":"/DigitalTwin/DT_organization/","createTime":1744882447323,"updateTime":1744882447323},"879028dd-bc98-43dc-b6ed-29690af4ce5b":{"id":"879028dd-bc98-43dc-b6ed-29690af4ce5b","entityCode":"ENTITY_school1","entityName":"学校","twinId":"a2c8d521d473471ba2aece630b8e9845","twinCode":"DT_organization","twinName":"组织","entityDataId":"DT_organization","abilityCode":"12416551122720","description":"","organizationId":"","entityType":1,"generateType":2,"lineagesPath":"/DigitalTwin/DT_organization","createTime":1744194478895,"updateTime":1744194478895}}
                """;
        TestMain service = new TestMain();
        Map<String, Object> map = service.objectMapper.readValue(json, new TypeReference<>() {});
        Node node = service.getOrganizationLinks("858cae89-9972-4b25-bcc2-fd8e195b4748", map, null);
        node = service.reverseNode(node);
        System.out.println(JSONUtil.toJsonStr(node));
    }

    public Node getOrganizationLinks(String organizationId, Map<String, Object> map, Node node){
        if(organizationId == null || !map.containsKey(organizationId)){
            return null;
        }
        // 获取当前组织实体
        DigitalTwinEntity orgEntity = objectMapper.convertValue(map.get(organizationId), DigitalTwinEntity.class); ;
        if (orgEntity == null) {
            return null;
        }
        // 创建当前节点
        Node currentNode = new Node(orgEntity.getId(), orgEntity.getEntityCode(), orgEntity.getEntityName());

        // 如果有父节点，则设置当前节点为其父节点的子节点
        if (node != null) {
            node.addChild(currentNode);
        }

        // 递归调用以处理下一级（实际上是向上构建）
        String parentOrganizationId = orgEntity.getOrganizationId();
        if (parentOrganizationId != null && !parentOrganizationId.isEmpty()) {
            getOrganizationLinks(parentOrganizationId, map, currentNode);
            return currentNode; // 返回父节点作为新的根节点
        }

        // 如果没有父节点，则当前节点就是根节点
        return currentNode;
    }

    public Node reverseNode(Node head) {
        Node prev = null;
        Node current = head;
        Node next = null;

        while (current != null) {
            next = current.getChildNode(); // 暂存下一个节点
            current.setChildNode(prev);    // 反转指针
            prev = current;               // prev 前移
            current = next;               // current 前移
        }

        return prev; // prev 最终指向新的头节点
    }

    @Getter
    @Setter
    @AllArgsConstructor
    public static class Node{
        String id;
        String code;
        String name;
        Node childNode;

        public Node(String id, String code, String name) {
            this.id = id;
            this.code = code;
            this.name = name;
            this.childNode = null;
        }

        // 添加子节点的方法
        public void addChild(Node child) {
            this.setChildNode(child);
        }
    }


    public static void test5() throws Exception {
        String propJson = """
                {"schema":[{"code":"PROP_qiangyinyong#Attr_latitude","dataType":"DOUBLE","name":"纬度","description":"","ordinal":0},{"code":"PROP_qiangyinyong#Attr_longitude","dataType":"DOUBLE","name":"经度","description":"","ordinal":0},{"code":"PROP_qiangyinyong#Attr_ontinuouscoordinates","dataType":"JSON_ARRAY","name":"连续坐标","description":"","ordinal":0},{"code":"PROP_yinyong#Attr_speed","dataType":"STRING","name":"射速","description":"","ordinal":0},{"code":"PROP_yinyong#Attr_444","dataType":"STRING","name":"333","description":"","ordinal":0},{"code":"PROP_yinyong#Attr_hangju","dataType":"STRING","name":"航距","description":"","ordinal":0},{"code":"PROP_ruoyinyong#Attr_333","dataType":"STRING","name":"333","description":"","ordinal":0},{"code":"PROP_ruoyinyong#Attr_long","dataType":"INT","name":"纬度","description":"long","ordinal":0},{"code":"PROP_ruoyinyong#Attr_height","dataType":"INT","name":"高度","description":"","ordinal":0},{"code":"PROP_ruoyinyong#Attr_dv","dataType":"STRING","name":"经度","description":"","ordinal":0}],"data":[{"PROP_qiangyinyong#Attr_latitude":33.568424,"PROP_yinyong#Attr_speed":"1111","PROP_yinyong#Attr_444":"4444","PROP_qiangyinyong#Attr_longitude":104.364785,"PROP_yinyong#Attr_hangju":"5555"}]}
                """;
        JSONObject jsonObject = new JSONObject(propJson);
        DataSet dataSet = DataSet.fromJSON(jsonObject);

        Mozilla mozilla = getScope();
        QueryParamList queryParamList = QueryParamUtilsLibrary.createQueryParamListWithAND(mozilla.context, mozilla.scope, new Object[]{}, null);
        QueryParam qp = QueryParamUtilsLibrary.createEqualQueryParam(mozilla.context, mozilla.scope, new Object[]{"PROP_yinyong#Attr_speed", "1111"}, null);
        QueryParam qp1 = QueryParamUtilsLibrary.createInQueryParam(mozilla.context, mozilla.scope, new Object[]{"PROP_yinyong#Attr_444", List.of("4444")}, null);
        queryParamList.addQueryParam(qp).addQueryParam(qp1);
        IFilter filter = queryParamList.getFilter();
        dataSet.filterRows(filter);
        System.out.println(dataSet.toJSON());
    }

    public static void test6() throws Exception {
        Mozilla mozilla = getScope();
        QueryParamList queryParamList = QueryParamUtilsLibrary.createQueryParamListWithAND(mozilla.context, mozilla.scope, new Object[]{}, null);
//        QueryParam qp = QueryParamUtilsLibrary.createGreaterEqualQueryParam(mozilla.context, mozilla.scope, new Object[]{"PROP_dateTimeTest#Attr_dateTimeStr", "2025-05-13 11:16:07"}, null);
//        QueryParam qp1 = QueryParamUtilsLibrary.createLessEqualQueryParam(mozilla.context, mozilla.scope, new Object[]{"PROP_dateTimeTest#Attr_dateTimeStr", "2025-05-14 19:16:07"}, null);

        QueryParam qp1 = QueryParamUtilsLibrary.createBetweenQueryParam(mozilla.context, mozilla.scope, new Object[]{"PROP_dateTimeTest#Attr_dateTimeStr", "2025-05-13 11:16:07", "2025-05-14 19:16:07"}, null);

        QueryParam qp2 = QueryParamUtilsLibrary.createEqualQueryParam(mozilla.context, mozilla.scope, new Object[]{"PROP_dateTimeTest#Attr_guoji", "中国"}, null);
        queryParamList.addQueryParam(qp1).addQueryParam(qp2);
        System.out.println(queryParamList.getFilter().toJSON().toString());
        String jonStr = "{\"filters\":[{\"filters\":[{\"fieldName\":\"PROP_dateTimeTest#Attr_dateTimeStr\",\"type\":\"GE\",\"value\":\"2025-05-13 11:16:07\"},{\"fieldName\":\"PROP_dateTimeTest#Attr_dateTimeStr\",\"type\":\"LE\",\"value\":\"2025-05-14 19:16:07\"}],\"type\":\"AND\"},{\"fieldName\":\"PROP_dateTimeTest#Attr_guoji\",\"type\":\"EQ\",\"value\":\"中国\"}],\"type\":\"AND\"}";
    }
}

