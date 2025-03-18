package com.zb.kl.kldtskeleton.llm.tool;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * @Author: wyt
 * @CreateTime: 2025-03-17  14:49
 * @Description: TODO
 */
@Getter
@Setter
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Memory {
    String userId;
    String sessionName;
    // 存储会话的记忆 key : sessionId,  value : 会话的记忆,   QASingle : 一次问答记录
    HashMap<String, List<QASingle>> memory = new HashMap<>();

    // 添加问答记录
    public Memory addQA(String sessionId, QASingle qaSingle) {
        memory.computeIfAbsent(sessionId, k -> new ArrayList<>()).add(qaSingle);
        return this;
    }

    // 获取特定会话的记忆
    public List<QASingle> getMemory(String sessionId) {
        return memory.getOrDefault(sessionId, new ArrayList<>());
    }

    // 清除特定会话的记忆
    public Memory clearMemory(String sessionId) {
        memory.remove(sessionId);
        return this;
    }

    // 清除所有记忆
    public Memory clearAllMemory() {
        memory.clear();
        return this;
    }
}
