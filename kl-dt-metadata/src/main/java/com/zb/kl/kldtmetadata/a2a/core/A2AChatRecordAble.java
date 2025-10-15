package com.zb.kl.kldtmetadata.a2a.core;

import java.util.List;
import java.util.Map;

/**
 * @date 2025/9/20 16:53
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
public interface A2AChatRecordAble {

    void save(String sessionId, String content, String abilityCode, String entityCode, String userId, String question, int supplementFlag);

    List<Map<String,Object>> get(String sessionId, String abilityCode, String entityCode);

    boolean delete(String sessionId, String abilityCode, String entityCode);

    List<Map<String, Object>> list(String entityCode, String abilityCode, String userId,String sessionId);
}
