package com.zb.kl.kldtskeleton.llm.tool;

import com.alibaba.fastjson.JSON;
import com.zb.kl.kldtskeleton.llm.Message;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * @Author: wyt
 * @CreateTime: 2025-03-18  10:32
 * @Description: 单次问答集合
 */
@Getter
@Setter
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class QASingle {
    List<Message> messages = new ArrayList<>();

    public QASingle addMessage(Message message) {
        messages.add(message);
        return this;
    }

    public QASingle addMessages(List<Message> messages) {
        this.messages.addAll(messages);
        return this;
    }

    public Message getLastMessage() {
        return messages.get(messages.size() - 1);
    }

    public String generateSummary() {
        Message message = getLastMessage();
        String content = message.getContent();
        if (null == content) {
            content = messages.get(messages.size() - 2).getContent();
        }
        if (null == content) {
            return "";
        }
        return content.substring(0, Math.min(content.length(), 200)) + "...";
    }

    public String toJson() {
        return new JSONArray(messages).toString();
    }

    public void fromJson(String json) {
        JSONArray messages = new JSONArray(json);
        messages.forEach(item -> {
            JSONObject messageJson = (JSONObject) item;
            Message message = new Message()
                    .setRole(messageJson.getString("role"));
            if (messageJson.has("content")) {
                message.setContent(messageJson.getString("content"));
            }
            if (messageJson.has("functionCall")) {
                message.setFunctionCall(new Function()
                        .setName(messageJson.getJSONObject("functionCall").getString("name"))
                        .setArguments(messageJson.getJSONObject("functionCall").getString("arguments")));
            }
            if (messageJson.has("name")) {
                message.setName(messageJson.getString("name"));
            }
            this.messages.add(message);
        });
    }

    public static void main(String[] args) {
        QASingle qaSingle = new QASingle();
        qaSingle.addMessage(new Message().setRole("user").setContent("你好"));
        qaSingle.addMessage(new Message().setRole("assistant").setContent(null).setFunctionCall(new Function().setName("get_current_weather").setArguments("{ \"location\": \"Boston, MA\"}")));
        qaSingle.addMessage(new Message().setRole("function").setContent("{\"temperature\": \"22\", \"unit\": \"celsius\", \"description\": \"Sunny\"}").setName("get_current_weather"));
        String json = qaSingle.toJson();
        System.out.println(json);
        qaSingle.getMessages().clear();

        qaSingle.fromJson(json);
        System.out.println(JSON.toJSONString(qaSingle.getMessages()));

    }
}
