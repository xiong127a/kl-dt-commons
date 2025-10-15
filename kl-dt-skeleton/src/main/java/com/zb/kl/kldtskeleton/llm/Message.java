package com.zb.kl.kldtskeleton.llm;

import com.zb.kl.kldtskeleton.llm.tool.Function;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

/**
 * @Author: wyt
 * @CreateTime: 2025-03-05  10:16
 * @Description: 对话中的单条消息
 */
@Getter
@Setter
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Message {
    // "user" 、 "assistant" 、 "function"
    // {"role": "user", "content": "What is the weather like in Boston?"}
    String role;
    String content;

    // 需要调用的函数和参数 {"role": "assistant", "content": null, "function_call": {"name": "get_current_weather", "arguments": "{ \"location\": \"Boston, MA\"}"}}
    Function functionCall;
    // 函数调用  {"role": "function", "name": "get_current_weather", "content": "{\"temperature\": "22", \"unit\": \"celsius\", \"description\": \"Sunny\"}"}
    String name;

    String taskId;

    @Override
    public String toString() {
        return role + ": " + content;
    }
}
