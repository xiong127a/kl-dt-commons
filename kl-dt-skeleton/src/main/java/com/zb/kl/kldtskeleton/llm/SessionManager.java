package com.zb.kl.kldtskeleton.llm;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @Author: wyt
 * @CreateTime: 2025-03-05  10:32
 * @Description: 会话管理
 */
@Getter
@Setter
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SessionManager {
    private Map<String, Conversation> sessions = new ConcurrentHashMap<>();

    public void startSession(String sessionId, Conversation conversation) {
        if (!sessions.containsKey(sessionId)) {
            sessions.put(sessionId, conversation);
        }
    }

    public Conversation getSession(String sessionId) {
        return sessions.get(sessionId);
    }

    public void endSession(String sessionId) {
        sessions.remove(sessionId);
    }

    /**
     * 添加消息到内存
     * @param sessionId
     * @param message
     */
    protected void addMessageToSession(String sessionId, Message message) {
        Conversation conversation = getSession(sessionId);
        if (conversation != null) {
            // 根据message的role来决定是否为问题或回答
            if ("user".equals(message.getRole())) {
                conversation.addQAUnit(new QAUnit().setQuestion(message));
            } else if ("assistant".equals(message.getRole())) {
                // 获取最后一个QAUnit并设置答案
                List<QAUnit> qaUnits = conversation.getQaUnits();
                if (!qaUnits.isEmpty()) {
                    QAUnit lastQA = qaUnits.get(qaUnits.size() - 1);
                    lastQA.setAnswer(message);
                }
            }
        }
    }
}
