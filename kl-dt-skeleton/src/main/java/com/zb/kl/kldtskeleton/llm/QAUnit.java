package com.zb.kl.kldtskeleton.llm;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

/**
 * @Author: wyt
 * @CreateTime: 2025-03-05  14:18
 * @Description: 问答结构
 */
@Getter
@Setter
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class QAUnit {
    Message question; // 用户的问题
    Message answer; // AI的回答

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        if (question != null) {
            sb.append("Question: ").append(question.getContent()).append("\n");
        }
        if (answer != null) {
            sb.append("Answer: ").append(answer.getContent());
        }
        return sb.toString();
    }

    public String toJson(String sessionId){
        JSONObject json = new JSONObject();
        if(question != null){
            json.put("question", question);
        }
        if(answer != null){
            json.put("answer", answer);
        }
        json.put("sessionId", sessionId);
        return json.toJSONString();
    }

    public void fromJson(String json){
        JSONObject jsonObject = JSON.parseObject(json);
        if(jsonObject.containsKey("question")){
            this.question = JSON.parseObject(jsonObject.getString("question"), Message.class);
        }
        if(jsonObject.containsKey("answer")){
            this.answer = JSON.parseObject(jsonObject.getString("answer"), Message.class);
        }
    }


    public static void main(String[] args) {
        String str = """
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
                			"code": "userPrompt",
                			"dataType": "STRING",
                			"name": "用户提示词",
                			"description": "用户提示词",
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
                			"vllmDatasource": "89",
                			"userPrompt": "You can interact with the computer using PythonExecute, save important content and information files through FileSaver, open browsers with BrowserUseTool, and retrieve information using GoogleSearch. PythonExecute: Execute Python code to interact with the computer system, data processing, automation tasks, etc. FileSaver: Save files locally, such as txt, py, html, etc. BrowserUseTool: Open, browse, and use web browsers.If you open a local HTML file, you must provide the absolute path to the file. GoogleSearch: Perform web information retrieval. Terminate: End the current interaction when the task is complete or when you need additional information from the user. Use this tool to signal that you've finished addressing the user's request or need clarification before proceeding further. Based on user needs, proactively select the most appropriate tool or combination of tools. For complex tasks, you can break down the problem and use different tools step by step to solve it. After using each tool, clearly explain the execution results and suggest the next steps. Always maintain a helpful, informative tone throughout the interaction. If you encounter any limitations or need more details, clearly communicate this to the user before terminating.",
                			"toolCodeArray": {
                				"customTools": [
                					"507a2b39-b6c2-4290-a814-d775a071b999"
                				]
                			}
                		}
                	]
                }
                """;
        JSONObject obj = JSON.parseObject(str);
        JSONArray array = obj.getJSONArray("data");
        JSONObject data = array.getJSONObject(0);
        System.out.println(data.toJSONString());
    }
}
