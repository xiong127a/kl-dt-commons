package com.zb.kl.kldtskeleton.llm;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * @Author: wyt
 * @CreateTime: 2025-03-05  10:29
 * @Description: 单个用户的对话会话
 */
@Getter
@Setter
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Conversation {
    String sessionId;
    String sessionName;
    CopyOnWriteArrayList<QAUnit> qaUnits = new CopyOnWriteArrayList<>();

    public void addQAUnit(QAUnit qaUnit) {
        qaUnits.add(qaUnit);
    }

    /**
     * 生成摘要
     */
    public String generateSummary() {
        StringBuilder history = new StringBuilder();
        for (QAUnit qa : qaUnits) {
            history.append(qa.toString()).append("\n---\n");
        }
        return history.substring(0, Math.min(history.length(), 100)) + "...";
    }

    public String toJson(){
        JSONObject json = new JSONObject();
        if(qaUnits != null && !qaUnits.isEmpty()){
            json.put("qaUnits", JSON.toJSON(qaUnits));
        }
        if(sessionName != null && !sessionName.isEmpty()){
            json.put("sessionName", sessionName);
        }
        json.put("sessionId", sessionId);
        return json.toJSONString();
    }

    /**
     * [
     *        {
     * 		"content": "你是谁",
     * 		"role": "user"
     *    },
     *    {
     * 		"content": "我是机器人",
     * 		"role": "assistant"
     *    },
     *    {
     * 		"content": "你都会做什么",
     * 		"role": "user"
     *    },
     *    {
     * 		"content": "什么都会",
     * 		"role": "assistant"
     *    }
     * ]
     * @return
     */
    public JSONArray qAUnitToJSON(){
        if(qaUnits == null || qaUnits.isEmpty()){
            return null;
        }
        JSONArray array = new JSONArray();
        int size = Math.min(qaUnits.size(), 50);
        for(int i = 0; i < size; i++){
            QAUnit qa = qaUnits.get(i);
            if(qa.getQuestion() != null){
                array.add(qa.getQuestion());
            }
            if(qa.getAnswer() != null){
                array.add(qa.getAnswer());
            }
        }
        return array;
    }

    public void fromJson(String json){
        JSONObject jsonObject = JSON.parseObject(json);
        if(jsonObject.containsKey("qaUnits")){
            List<QAUnit> qaUnits = JSON.parseArray(jsonObject.getString("qaUnits"), QAUnit.class);
            this.qaUnits.addAll(qaUnits);
        }
        if(jsonObject.containsKey("sessionName")){
            this.sessionName = jsonObject.getString("sessionName");
        }
        if(jsonObject.containsKey("sessionId")){
            this.sessionId = jsonObject.getString("sessionId");
        }
    }

    public static void main(String[] args) {
        Conversation conversation = new Conversation();
        conversation.setSessionId("123");
        conversation.setSessionName("test");
        conversation.addQAUnit(new QAUnit().setQuestion(new Message().setRole("user").setContent("你是谁"))
                .setAnswer(new Message().setRole("assistant").setContent("我是机器人")));
        conversation.addQAUnit(new QAUnit().setQuestion(new Message().setRole("user").setContent("你都会做什么"))
                .setAnswer(new Message().setRole("assistant").setContent("什么都会")));
        String json = conversation.toJson();
        System.out.println(json);

        Conversation c1 = new Conversation();
        c1.fromJson(json);
        System.out.println(JSON.toJSONString(c1));

        System.out.println(c1.qAUnitToJSON());
    }
}
