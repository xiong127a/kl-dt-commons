package com.zb.kl.kldtskeleton.llm;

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
    // "user" 或 "assistant"
    String role;
    String content;

    @Override
    public String toString() {
        return role + ": " + content;
    }
}
