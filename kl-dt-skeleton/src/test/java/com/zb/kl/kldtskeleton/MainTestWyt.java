package com.zb.kl.kldtskeleton;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.kldtmetadata.metadata.ConfigurationTableDefinition;
import com.zb.kl.kldtmetadata.metadata.DataSchemaDefinition;
import com.zb.kl.kldtmetadata.metadata.FieldDefinition;
import com.zb.kl.kldtmetadata.model.ConfigurationTableDataSet;
import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.kldtmetadata.types.basictypes.BasicJSON;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtskeleton.handlers.adapters.JavaScriptWrapFactory;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Ignore;
import org.junit.Test;
import org.mozilla.javascript.Context;
import org.mozilla.javascript.Scriptable;
import org.mozilla.javascript.ScriptableObject;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author: wyt
 * @CreateTime: 2024-11-15  14:11
 * @Description: TODO
 */
public class MainTestWyt {


    @Test
    @Ignore
    public void test(){
        // 创建一个 org.json.JSONObject 实例
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("name", "John Doe");
        jsonObject.put("age", 30);
        jsonObject.put("city", "New York");

        // 将 JSONObject 转换为 JSON 字符串
        String jsonString = jsonObject.toString();

        // 使用 Rhino JavaScript 引擎
        Context context = Context.enter();
        try {
            // 初始化标准对象 (如 Object, Function, Array 等)
            Scriptable scope = context.initStandardObjects();

            // 将 JSON 字符串转换为 JavaScript 对象
            Object jsObject = context.evaluateString(scope, "JSON.parse('" + jsonString.replace("'", "\\'") + "')", "JSON Input", 1, null);

            // 访问 JavaScript 对象中的属性
            String name = Context.toString(ScriptableObject.getProperty((Scriptable) jsObject, "name"));
            int age = (int) ScriptableObject.getProperty((Scriptable) jsObject, "age");
            String city = Context.toString(ScriptableObject.getProperty((Scriptable) jsObject, "city"));

            System.out.println("Name: " + name);
            System.out.println("Age: " + age);
            System.out.println("City: " + city);
        } finally {
            // 退出 Rhino 上下文
            Context.exit();
        }
    }

    String jsonObject = """
            {
                                "company": {
                    "name": "Tech Innovations Inc.",
                            "address": "123 Tech Road, Innovation City, CA 90210",
                            "departments": [
                    {
                        "name": "Engineering",
                            "manager": {
                        "firstName": "John",
                                "lastName": "Doe",
                                "email": "john.doe@techinnovations.com",
                                "phone": "+1-555-1234"
                    },
                        "employees": [
                        {
                            "firstName": "Alice",
                                "lastName": "Smith",
                                "email": "alice.smith@techinnovations.com",
                                "phone": "+1-555-5678",
                                "role": "Software Engineer",
                                "projects": [
                            {
                                "name": "Project Alpha",
                                    "status": "In Progress",
                                    "startDate": "2023-01-01",
                                    "endDate": "2024-06-30",
                                    "teamMembers": [
                                {
                                    "firstName": "Alice",
                                        "lastName": "Smith",
                                        "role": "Lead Developer"
                                },
                                {
                                    "firstName": "Bob",
                                        "lastName": "Johnson",
                                        "role": "Developer"
                                }
                            ]
                            },
                            {
                                "name": "Project Beta",
                                    "status": "Completed",
                                    "startDate": "2022-07-01",
                                    "endDate": "2023-12-31",
                                    "teamMembers": [
                                {
                                    "firstName": "Alice",
                                        "lastName": "Smith",
                                        "role": "Developer"
                                },
                                {
                                    "firstName": "Charlie",
                                        "lastName": "Brown",
                                        "role": "QA Engineer"
                                }
                            ]
                            }
                        ]
                        },
                        {
                            "firstName": "Bob",
                                "lastName": "Johnson",
                                "email": "bob.johnson@techinnovations.com",
                                "phone": "+1-555-9012",
                                "role": "Software Engineer",
                                "projects": [
                            {
                                "name": "Project Alpha",
                                    "status": "In Progress",
                                    "startDate": "2023-01-01",
                                    "endDate": "2024-06-30",
                                    "teamMembers": [
                                {
                                    "firstName": "Alice",
                                        "lastName": "Smith",
                                        "role": "Lead Developer"
                                },
                                {
                                    "firstName": "Bob",
                                        "lastName": "Johnson",
                                        "role": "Developer"
                                }
                            ]
                            },
                            {
                                "name": "Project Gamma",
                                    "status": "Planned",
                                    "startDate": "2024-07-01",
                                    "endDate": "2025-06-30",
                                    "teamMembers": [
                                {
                                    "firstName": "Bob",
                                        "lastName": "Johnson",
                                        "role": "Lead Developer"
                                },
                                {
                                    "firstName": "David",
                                        "lastName": "Wilson",
                                        "role": "Developer"
                                }
                            ]
                            }
                        ]
                        }
                    ]
                    },
                    {
                        "name": "Marketing",
                            "manager": {
                        "firstName": "Emily",
                                "lastName": "Davis",
                                "email": "emily.davis@techinnovations.com",
                                "phone": "+1-555-3456"
                    },
                        "employees": [
                        {
                            "firstName": "Frank",
                                "lastName": "Miller",
                                "email": "frank.miller@techinnovations.com",
                                "phone": "+1-555-7890",
                                "role": "Marketing Specialist",
                                "projects": [
                            {
                                "name": "Campaign A",
                                    "status": "In Progress",
                                    "startDate": "2023-01-01",
                                    "endDate": "2023-12-31",
                                    "teamMembers": [
                                {
                                    "firstName": "Frank",
                                        "lastName": "Miller",
                                        "role": "Lead Marketer"
                                },
                                {
                                    "firstName": "Grace",
                                        "lastName": "Harris",
                                        "role": "Marketer"
                                }
                            ]
                            }
                        ]
                        },
                        {
                            "firstName": "Grace",
                                "lastName": "Harris",
                                "email": "grace.harris@techinnovations.com",
                                "phone": "+1-555-1122",
                                "role": "Marketing Specialist",
                                "projects": [
                            {
                                "name": "Campaign A",
                                    "status": "In Progress",
                                    "startDate": "2023-01-01",
                                    "endDate": "2023-12-31",
                                    "teamMembers": [
                                {
                                    "firstName": "Frank",
                                        "lastName": "Miller",
                                        "role": "Lead Marketer"
                                },
                                {
                                    "firstName": "Grace",
                                        "lastName": "Harris",
                                        "role": "Marketer"
                                }
                            ]
                            }
                        ]
                        }
                    ]
                    }
                ]
                }
            }
            """;

    @Test
    public void test2() throws Exception {
        JSONObject jsonObj = new JSONObject(jsonObject);
        BasicJSON json = BasicJSON.convertFromObject(jsonObj);

        JavaScriptWrapFactory wrapFactory = new JavaScriptWrapFactory();
        Context context = Context.enter();
        context.setWrapFactory(wrapFactory);
        context.setOptimizationLevel(0);
        ScriptableObject scope = context.initStandardObjects();

//        // 将 JSON 字符串转换为 JavaScript 对象
//        Object jsObject = context.evaluateString(scope, "JSON.parse('" + str + "')", "JSON Input", 1, null);
//        NativeObject nativeObject = (NativeObject) jsObject;
//        // 访问 JavaScript 对象中的属性
//        String name = Context.toString(ScriptableObject.getProperty((Scriptable) jsObject, "company"));
//        System.out.println(name);
        ScriptableObject.putProperty(scope, "reusltJson", Context.javaToJS(json.getValue(), scope));
        Object result = context.evaluateString(scope, "JSON.stringify(reusltJson);", "Source", 1, null);

//        Map<String, String> javaMap = new HashMap<>();
//        javaMap.put("name", "Alice");
//        javaMap.put("company", "Alibaba");
//
//        // 将 Java 对象放入 JavaScript 上下文中
//        ScriptableObject.putProperty(scope, "javaMap", Context.javaToJS(javaMap, scope));
//
//        // 执行 JavaScript 代码，访问 Java 对象
//        Object result = context.evaluateString(scope, "javaMap.company;", "Source", 1, null);

        // 输出结果
        System.out.println(Context.toString(result)); // 输出 Alibaba
    }

    private static final ObjectMapper objectMapper = new ObjectMapper();
    @Test
    public void test3() throws Exception {
        String json = """
                [
                	{
                		"code": "prompt",
                		"description": "提示词",
                		"hidden": false,
                		"items": [
                			{
                				"code": "systemPrompt",
                				"dataType": "STRING",
                				"description": "系统提示词",
                				"extraInfos": {},
                				"name": "系统提示词",
                				"order": 1
                			},
                			{
                				"code": "userPrompt",
                				"dataType": "STRING",
                				"description": "用户提示词",
                				"extraInfos": {},
                				"name": "用户提示词",
                				"order": 2
                			}
                		],
                		"multiRow": false,
                		"name": "提示词",
                		"order": 0,
                		"sourceCode": "AIAgent",
                		"sourceType": "Builtin"
                	},
                	{
                		"code": "datasource",
                		"description": "大模型",
                		"hidden": false,
                		"items": [
                			{
                				"code": "vllmDatasource",
                				"dataType": "STRING",
                				"description": "VLLM数据源",
                				"extraInfos": {},
                				"name": "VLLM数据源",
                				"order": 1
                			}
                		],
                		"multiRow": false,
                		"name": "大模型",
                		"order": 1,
                		"sourceCode": "AIAgent",
                		"sourceType": "Builtin"
                	},
                	{
                		"code": "mcp",
                		"description": "MCP服务配置",
                		"hidden": false,
                		"items": [
                			{
                				"code": "url",
                				"dataType": "STRING",
                				"description": "MCP服务路径配置",
                				"extraInfos": {},
                				"name": "MCP服务路径配置",
                				"order": 1
                			},
                			{
                				"code": "name",
                				"dataType": "STRING",
                				"description": "MCP服务名称",
                				"extraInfos": {},
                				"name": "MCP服务名称",
                				"order": 2
                			},
                			{
                				"code": "description",
                				"dataType": "STRING",
                				"description": "MCP服务描述",
                				"extraInfos": {},
                				"name": "MCP服务描述",
                				"order": 3
                			}
                		],
                		"multiRow": true,
                		"name": "MCP服务配置",
                		"order": 2,
                		"sourceCode": "AIAgent",
                		"sourceType": "Builtin"
                	}
                ]
                """;
        List<ConfigurationTableDefinition> configList = objectMapper.readValue(json, new TypeReference<>() {});
        Map<String, ConfigurationTableDefinition> configurationTableDefinitionMap = configList.stream().collect(Collectors.toMap(ConfigurationTableDefinition::getCode, p -> p));

        String settingInfo = """
                {
                	"prompt": [
                		{
                			"systemPrompt": "你是个英雄联盟智能AI，上知天文，下知地理",
                			"userPrompt": "宇宙有多大"
                		}
                	],
                	"datasource": [
                		{
                			"vllmDatasource": "1124"
                		}
                	],
                	"mcp": [
                		{
                			"url": "http://localhost:8080",
                			"name": "提莫",
                			"description": "体型并不能说明一切"
                		},
                		{
                			"url": "http://localhost:8089",
                			"name": "时间刺客艾克",
                			"description": "时间不在于你拥有多少,而在于你怎样使用"
                		}
                	]
                }
                """;
        boolean isChange = false;
        DataSchemaDefinition ds;
        List<ConfigurationTableDataSet> configs = new ArrayList<>();
        JSONObject jsonObject = new JSONObject(settingInfo);
        for (Iterator<String> it = jsonObject.keys(); it.hasNext(); ) {
            String key = it.next();
            ConfigurationTableDefinition definition = configurationTableDefinitionMap.get(key);
            if(definition == null){
                isChange = true;
                it.remove();
                continue;
            }
            ConfigurationTableDataSet config = new ConfigurationTableDataSet();
            config.setCode(definition.getCode()).setName(definition.getName()).setDescription(definition.getDescription())
                    .setHidden(definition.getHidden()).setMultiRow(definition.getMultiRow()).setOrder(definition.getOrder());
            // 添加Schema字段定义
            ds = new DataSchemaDefinition();
            Map<String, FieldDefinition> fieldMap = new HashMap<>();
            for(FieldDefinition field : definition.getItems()){
                ds.addFieldDefinition(field);
                fieldMap.put(field.getCode(), field);
            }
            config.setSchema(ds);
            JSONArray itemJson = jsonObject.getJSONArray(key);
            for(int i = 0; i < itemJson.length(); i++){
                JSONObject item = itemJson.getJSONObject(i);
                KVCollection result = new KVCollection();
                for(Iterator<String> field = item.keys(); field.hasNext();){
                    String fieldCode = field.next();
                    if(!fieldMap.containsKey(fieldCode)){
                        isChange = true;
                        field.remove();
                        continue;
                    }
                    result.put(fieldCode, DataType.convertToPrimitive(item.get(fieldCode), fieldMap.get(fieldCode).getDataType()));
                }
                config.addRow(result);
            }
            configs.add(config);
        }
        if(isChange){
            System.out.println(jsonObject);
        }
        System.out.println(configs);
    }
}
