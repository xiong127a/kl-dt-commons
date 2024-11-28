package com.zb.kl.kldtskeleton;

import cn.hutool.json.JSONUtil;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntity;
import com.zb.kl.kldtmetadata.types.basictypes.BasicJSON;
import com.zb.kl.kldtmetadata.utils.JSONUtilities;
import com.zb.kl.kldtskeleton.handlers.adapters.JavaScriptWrapFactory;
import org.json.JSONObject;
import org.junit.Ignore;
import org.junit.Test;
import org.mozilla.javascript.Context;
import org.mozilla.javascript.NativeObject;
import org.mozilla.javascript.Scriptable;
import org.mozilla.javascript.ScriptableObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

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
}
