package com.zb.kl.kldtskeleton.skeleton.agent;

import com.zb.kl.kldtcommons.entity.LLMConfiguration;
import com.zb.kl.kldtmetadata.metadata.annotations.*;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtskeleton.entity.AgentState;
import com.zb.kl.kldtskeleton.entity.LocalStoreInfo;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import lombok.AccessLevel;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONObject;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

/**
 * @date 2025/6/14 11:52
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Slf4j
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
@KLConfigurationTables(definitions = {
        @KLConfigurationTable(code = "prompt", name = "提示词", description = "提示词", order = 0, items = {
                @KLFieldDefinition(code = "systemPrompt", name = "系统提示词", dataType = "STRING", description = "系统提示词", ordinal = 1),
                @KLFieldDefinition(code = "userPrompt", name = "步骤提示词", dataType = "STRING", description = "用户提示词", ordinal = 2)
        }),
        @KLConfigurationTable(code = "datasource", name = "大模型", description = "大模型", order = 1, items = {
                @KLFieldDefinition(code = "vllmDatasource", name = "VLLM数据源", dataType = "STRING", description = "VLLM数据源", ordinal = 1)
        })
})
@KLDigitalTwin(code = "PlanMagicAgent", name = "带规划能力的MagicAgent", description = "带规划能力的MagicAgent")
public class PlanMagicAgent extends ToolAgent {
    @Override
    public Flux<String> executeTask(
            @KLServiceParameter(code = "task", name = "用户问题", description = "用户问题", dataType = "STRING", extraInfos = {"isRequired:true"}) String task,
            @KLServiceParameter(code = "userId", name = "用户id", description = "用户id", dataType = "STRING", extraInfos = {"isRequired:true"}) String userId,
            @KLServiceParameter(code = "sessionId", name = "会话id", description = "会话id", dataType = "STRING", extraInfos = {"isRequired:true"}) String sessionId,
            @KLServiceParameter(code = "withPlan", name = "是否使用规划功能", description = "是否使用规划功能：是-true，否-false", dataType = "BOOLEAN", extraInfos = {"isRequired:false"}) Boolean withPlan
    ) {
        log.info("执行任务:task={} userId={} sessionId={} withPlan={}", task, userId, sessionId, withPlan);

        // 创建一个 Sink，用于发布实时数据流
        Sinks.Many<String> eventSink = Sinks.many().multicast().onBackpressureBuffer();
        try {
            if (null != getAgentState() && !AgentState.IDLE.equals(getAgentState())) {
                eventSink.tryEmitNext("智能体状态非空闲，请稍后再试\\n");
                eventSink.tryEmitComplete();
                return eventSink.asFlux();
            }

            LocalStoreInfo storeInfo = ThreadLocalUtil.getLocalStoreInfo();
            if (storeInfo == null) {
                return interruptExecutionReturn(eventSink, "executeTask LocalStoreInfo is null\\n", sessionId);
            }

            LLMConfiguration llmConfiguration = llmConfigurationMapper.getConfigurationByEntityCode(storeInfo.getEntityCode());
            if (llmConfiguration == null || StringUtils.isBlank(llmConfiguration.getSettingInfo())) {
                return interruptExecutionReturn(eventSink, "executeTask llmConfiguration is null\\n", sessionId);
            }
            DataSet settingInfo = DataSet.fromJSON(new JSONObject(llmConfiguration.getSettingInfo()));

            eventSink.tryEmitNext("开始处理您的任务...\\n");
            final LocalStoreInfo localStoreInfo = ThreadLocalUtil.getLocalStoreInfo();
            executorService.execute(() -> {

                this.sessioThreadMap.put(sessionId, String.valueOf(Thread.currentThread().getId()));
                ThreadLocalUtil.setLocalStoreInfo(localStoreInfo);

                reActAndSaveSession(task, userId, sessionId, settingInfo, eventSink, false);
            });

            return eventSink.asFlux();
        } catch (Exception e) {
            log.error("组装工具信息、记忆信息失败", e);
            return interruptExecutionReturn(eventSink, "组装工具信息、记忆信息失败\\n", sessionId);
        }
    }


}
