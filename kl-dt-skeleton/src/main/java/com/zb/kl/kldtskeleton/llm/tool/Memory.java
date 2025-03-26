package com.zb.kl.kldtskeleton.llm.tool;

import com.zb.kl.kldtmetadata.utils.JSONUtilities;
import com.zb.kl.kldtppp.tsdb.TSDBPersistence;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.*;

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
    // 存储会话的记忆 key : sessionId,  value : 会话的记忆,   QASingle : 一次问答记录
    HashMap<String, List<QASingle>> memory = new HashMap<>();

    // 添加问答记录
    public Memory addQA(String sessionId, QASingle qaSingle) {
        memory.computeIfAbsent(sessionId, k -> new ArrayList<>()).add(qaSingle);
        return this;
    }

    // 获取openTSDB中的记忆
    public List<QASingle> getQASingles(String sessionId, TSDBPersistence tsdbPersistence) {
        List<QASingle> memoryList = memory.get(sessionId);
        if (memoryList == null) {
            memoryList = new ArrayList<>();
            List<Map<String, Object>> list = tsdbPersistence.getLlmChatHistory(sessionId);
            if (list != null && !list.isEmpty()) {
                Object object = list.get(0).get("dps");
                if (object != null) {
                    // 填充会话记录
                    LinkedHashMap<String, Object> map = (LinkedHashMap<String, Object>) object;

                    Map.Entry<String, Object> maxEntry = map.entrySet().stream()
                            .max(Comparator.comparingInt(entry -> Integer.parseInt(entry.getKey())))
                            .orElse(null);

                    Object maxValue = maxEntry != null ? maxEntry.getValue() : null;
                    if (null == maxValue) {
                        return memoryList;
                    }

                    JSONArray jsonArray = JSONUtilities.readJSONArray(maxValue.toString());
                    for (Object o : jsonArray) {
                        JSONObject jsonObject = JSONUtilities.readJSON(o.toString());

                        QASingle qaSingle = new QASingle();
                        qaSingle.fromJson(jsonObject.optString("messages"));
                        memoryList.add(qaSingle);
                    }
                }
            }
            memory.put(sessionId, memoryList);
        }
        return memoryList;
    }

    public List<QASingle> getQASingles(String sessionId) {
        return memory.get(sessionId);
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
