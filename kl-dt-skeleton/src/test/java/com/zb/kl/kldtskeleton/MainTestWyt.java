package com.zb.kl.kldtskeleton;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.kldtmetadata.metadata.ConfigurationTableDefinition;
import com.zb.kl.kldtmetadata.metadata.DataSchemaDefinition;
import com.zb.kl.kldtmetadata.metadata.FieldDefinition;
import com.zb.kl.kldtmetadata.model.ConfigurationTableDataSet;
import com.zb.kl.kldtmetadata.types.DataSet;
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
    public void test() {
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
                		"sourceCode": "ToolAgent",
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
                		"sourceCode": "ToolAgent",
                		"sourceType": "Builtin"
                	},
                	{
                		"code": "toolList",
                		"description": "当前智能体可用的工具集合",
                		"hidden": false,
                		"items": [
                			{
                				"code": "toolCodeArray",
                				"dataType": "JSON",
                				"description": "当前智能体可用的工具编码集合",
                				"extraInfos": {},
                				"name": "工具编码集合",
                				"order": 1
                			}
                		],
                		"multiRow": false,
                		"name": "工具集合",
                		"order": 2,
                		"sourceCode": "ToolAgent",
                		"sourceType": "Builtin"
                	},
                	{
                		"code": "reAct",
                		"description": "reAct配置",
                		"hidden": false,
                		"items": [
                			{
                				"code": "maxSteps",
                				"dataType": "STRING",
                				"description": "反思最大执行次数",
                				"extraInfos": {},
                				"name": "反思最大执行次数",
                				"order": 1
                			}
                		],
                		"multiRow": false,
                		"name": "reAct配置",
                		"order": 3,
                		"sourceCode": "ToolAgent",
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
                			},
                			{
                				"code": "code",
                				"dataType": "STRING",
                				"description": "MCP服务code",
                				"extraInfos": {},
                				"name": "MCP服务code",
                				"order": 4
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
        List<ConfigurationTableDefinition> configList = objectMapper.readValue(json, new TypeReference<>() {
        });
        Map<String, ConfigurationTableDefinition> configurationTableDefinitionMap = configList.stream().collect(Collectors.toMap(ConfigurationTableDefinition::getCode, p -> p));

        String settingInfo = """
                {
                	"datasource": [
                		{
                			"vllmDatasource": "122"
                		}
                	],
                	"toolList": [
                		{
                			"toolCodeArray": {
                				"customTools": [
                					"507a2b39-b6c2-4290-a814-d775a071b999"
                				],
                				"internalTools": [
                					"magicAgentTool",
                					"browserUse"
                				]
                			}
                		}
                	],
                	"prompt": [
                		{
                			"systemPrompt": "你是MagicAIAgent，一个全能的人工智能助手，旨在解决用户提出的任何任务和问题。你可以使用各种工具来高效地完成复杂的请求。无论是编程、信息检索、文件处理还是网页浏览，你都可以处理。",
                			"userPrompt": "您可以使用magicAgentTool将本地电脑上录制的鼠标和键盘的操作进行回放执行，通过fileSaver保存重要内容和信息文件，使用browserUse打开浏览器。magicAgentTool：将本地电脑上录制的鼠标和键盘的操作进行回放执行。fileSaver：在本地保存文件，如txt、py、html等。browserUse：打开、浏览和使用网络浏览器,并返回执行结果。如果打开本地HTML文件，则必须提供文件的绝对路径。terminate：当任务完成或需要用户提供额外信息时，结束当前交互。使用此工具表明您已经完成了对用户请求的处理，或者需要在进一步进行之前进行澄清。根据用户需求，主动选择最合适的工具或工具组合。对于复杂的任务，您可以分解问题并使用不同的工具逐步解决。使用每个工具后，请尝试基于工具结果总结分析，如果可以回答，就不要继续调用工具；如果仍然不能回答，清楚地解释执行结果并建议下一步。"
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
            if (definition == null) {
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
            for (FieldDefinition field : definition.getItems()) {
                ds.addFieldDefinition(field);
                fieldMap.put(field.getCode(), field);
            }
            config.setSchema(ds);
            JSONArray itemJson = jsonObject.getJSONArray(key);
            for (int i = 0; i < itemJson.length(); i++) {
                JSONObject item = itemJson.getJSONObject(i);
                KVCollection result = new KVCollection();
                for (Iterator<String> field = item.keys(); field.hasNext(); ) {
                    String fieldCode = field.next();
                    if (!fieldMap.containsKey(fieldCode)) {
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
        if (isChange) {
            System.out.println(jsonObject);
        }
        System.out.println(configs);
    }

    @Test
    public void test4() throws Exception {
        String dataBaseJson = """
                {
                	"schema": [
                		{
                			"code": "systemPrompt",
                			"dataType": "STRING",
                			"name": "系统提示词",
                			"description": "系统提示词",
                			"ordinal": 0
                		},
                		{
                			"code": "nextStepPrompt",
                			"dataType": "STRING",
                			"name": "下一步提示词",
                			"description": "下一步提示词",
                			"ordinal": 1
                		},
                		{
                			"code": "vllmDatasource",
                			"dataType": "STRING",
                			"name": "VLLM数据源",
                			"description": "VLLM数据源",
                			"ordinal": 2
                		},
                		{
                			"code": "toolCodeArray",
                			"dataType": "JSON",
                			"name": "工具编码集合",
                			"description": "工具编码集合",
                			"ordinal": 3
                		}
                	],
                	"data": [
                		{
                			"systemPrompt": "You are ManusAIAgent, an all-capable AI assistant, aimed at solving any task presented by the user. You have various tools at your disposal that you can call upon to efficiently complete complex requests. Whether it's programming, information retrieval, file processing, or web browsing, you can handle it all.",
                			"vllmDatasource": "1112",
                			"nextStepPrompt": "You can interact with the computer using PythonExecute, save important content and information files through FileSaver, open browsers with BrowserUseTool, and retrieve information using GoogleSearch. PythonExecute: Execute Python code to interact with the computer system, data processing, automation tasks, etc. FileSaver: Save files locally, such as txt, py, html, etc. BrowserUseTool: Open, browse, and use web browsers.If you open a local HTML file, you must provide the absolute path to the file. GoogleSearch: Perform web information retrieval. Terminate: End the current interaction when the task is complete or when you need additional information from the user. Use this tool to signal that you've finished addressing the user's request or need clarification before proceeding further. Based on user needs, proactively select the most appropriate tool or combination of tools. For complex tasks, you can break down the problem and use different tools step by step to solve it. After using each tool, clearly explain the execution results and suggest the next steps. Always maintain a helpful, informative tone throughout the interaction. If you encounter any limitations or need more details, clearly communicate this to the user before terminating.",
                			"toolCodeArray": {
                				"internalTools": [
                					"browserUse",
                					"fileSaver",
                					"baiduSearch"
                				],
                				"customTools": [
                					"magicAgentTool_9d1e0121-de7d-47e3-9589-f4fa1a11ba43",
                					"magicAgentTool_caa4059d-5182-4ed3-8fa5-54e5f139529e"
                				]
                			}
                		}
                	]
                }
                """;
        JSONObject json = new JSONObject(dataBaseJson);
        DataSet dataSet = DataSet.fromJSON(json);
        KVCollection row = dataSet.getFirstRow();
        if(row == null){
            return;
        }
        JSONObject jsonObject = new JSONObject();
        if(row.containsKey("systemPrompt") || row.containsKey("nextStepPrompt")){
            JSONArray promptArray = new JSONArray();
            JSONObject promptObj = new JSONObject();
            if(row.containsKey("systemPrompt")){
                promptObj.put("systemPrompt", row.getStringValue("systemPrompt"));
            }
            if(row.containsKey("nextStepPrompt")){
                promptObj.put("userPrompt", row.getStringValue("nextStepPrompt"));
            }
            promptArray.put(promptObj);
            jsonObject.put("prompt", promptArray);
        }
        if(row.containsKey("vllmDatasource")){
            JSONArray array = new JSONArray();
            JSONObject obj = new JSONObject();
            obj.put("vllmDatasource", row.getStringValue("vllmDatasource"));
            array.put(obj);
            jsonObject.put("datasource", array);
        }
        if(row.containsKey("toolCodeArray")){
            JSONArray array = new JSONArray();
            JSONObject obj = new JSONObject();
            obj.put("toolCodeArray", new JSONObject(row.getStringValue("toolCodeArray")));
            array.put(obj);
            jsonObject.put("toolList", array);
        }
        System.out.println(jsonObject);
    }
}
