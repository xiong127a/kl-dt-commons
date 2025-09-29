package com.zb.kl.kldtmetadata.a2a.core;

import org.json.JSONArray;

import java.util.List;
import java.util.Map;

/**
 * @date 2025/9/29 9:52
 * @author chenghuikang
 * @version 1.0
 * @description 子任务状态记录
 **/
public interface SubTaskRecordAble {
    Boolean save(String taskId, JSONArray subTasks,String abilityCode, String entityCode);

    List<Map<String, Object>> list(String taskId,String abilityCode, String entityCode);
}
