package com.zb.kl.kldtskeleton.llm;

import com.alibaba.fastjson.JSON;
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

}
