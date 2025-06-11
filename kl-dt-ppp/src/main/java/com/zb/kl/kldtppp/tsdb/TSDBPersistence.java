package com.zb.kl.kldtppp.tsdb;

import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtppp.entity.dto.*;

import java.util.List;
import java.util.Map;

/**
 * @date 2024/8/23 14:57
 * @author chenghuikang
 * @version 1.0
 * @description TSDB CURD接口(实体-时序类型面属性持久化接口)
 **/
public interface TSDBPersistence {

    /**
     *  {
     *     "metric": "sys.cpu.nice", // value = entityCdoe#entityPropCode#aspectAttrCode
     *     "timestamp": 1346846405,
     *     "value": "197A",
     *     "tags": {
     *         "abilityCode": "entityPropCode"
     *     }
     *  }
     *
     * @param tsdbSaveDto
     * @return
     */
    boolean save(TSDBSaveDto<?, ?> tsdbSaveDto);

    DataSet get(TSDBSingleAspectQueryDto tsdbSingleAspectQueryDto);

    DataSet get(TSDBMultiAspectQueryDto tsdbMultiAspectQueryDto);


    /**
     * 保存LLM会话历史
     *  {
     *     "metric": "llmChatHistory_12", // 会话唯一标志:llmChatHistory_【sessionid】
     *     "timestamp": 1346846405,
     *     "value": "[{\"role\":\"system\",\"content\":\"你是一个医生\"},{\"role\":\"user\",\"content\":\"感冒发烧吃什么药副作用小\"},{\"role\":\"assistant\",\"content\":\"连花清瘟\",\"tool_calls\":null}]"
     *  }
     *
     * @param tsdbLlmSaveDto
     * @return
     */
    boolean saveLlmChatHistory(TSDBLlmSaveDto tsdbLlmSaveDto);

    /**
     * 通过sessionid查询大模型会话历史数据
     * @param sessionid
     * @return
     */
    List<Map<String, Object>> getLlmChatHistory(String sessionid);

    /**
     * 保存功能树
     * @param functionTreeSaveDto
     * @return
     */
    boolean saveFunctionTree(FunctionTreeDto functionTreeSaveDto);

    /**
     * 通过实体code查询功能树
     * @param entityCode
     * @return
     */
    FunctionTreeDto getFunctionTree(String entityCode);


}
