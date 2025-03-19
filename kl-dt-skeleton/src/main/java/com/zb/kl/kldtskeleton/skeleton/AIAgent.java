package com.zb.kl.kldtskeleton.skeleton;

import com.alibaba.fastjson.JSON;
import com.zb.kl.kldtmetadata.metadata.annotations.*;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.zb.kl.kldtcommons.entity.LLMChat;
import com.zb.kl.kldtcommons.utils.SnowflakeIdWorker;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceParameter;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceResult;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtppp.entity.dto.TSDBLlmSaveDto;
import com.zb.kl.kldtppp.tsdb.TSDBPersistence;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystem;
import com.zb.kl.kldtskeleton.entity.AgentState;
import com.zb.kl.kldtskeleton.llm.Message;
import com.zb.kl.kldtskeleton.llm.tool.Memory;
import com.zb.kl.kldtskeleton.llm.tool.QASingle;
import com.zb.kl.kldtskeleton.managers.AspectModelManager;
import com.zb.kl.kldtskeleton.managers.DigitalSystemManager;
import com.zb.kl.kldtskeleton.mapper.LLMChatMapper;
import com.zb.kl.kldtskeleton.utils.SpringContextUtil;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.ignite.internal.util.typedef.internal.S;
import reactor.core.publisher.Flux;

import java.util.*;

/**
 * @date 2025/3/18 10:35
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Slf4j
@Getter
@Setter
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
@KLConfigurationTables(definitions = {
        @KLConfigurationTable(code = "prompt", name = "提示词", description = "提示词", hidden = false, multiRow = false, order = 0, items = {
                @KLFieldDefinition(code = "systemPrompt", name = "系统提示词", dataType = "STRING", description = "系统提示词", ordinal = 1),
                @KLFieldDefinition(code = "userPrompt", name = "用户提示词", dataType = "STRING", description = "用户提示词", ordinal = 2)
        }),
        @KLConfigurationTable(code = "datasource", name = "数据源", description = "数据源", hidden = false, multiRow = false, order = 1, items = {
                @KLFieldDefinition(code = "vllmDatasource", name = "VLLM数据源", dataType = "STRING", description = "VLLM数据源", ordinal = 1)
        }),
        @KLConfigurationTable(code = "toolList", name = "工具集合", description = "当前智能体可用的工具集合", hidden = false, multiRow = false, order = 2, items = {
                @KLFieldDefinition(code = "toolCodeArray", name = "工具编码集合", dataType = "STRING_ARRAY", description = "当前智能体可用的工具编码集合", ordinal = 1)
        })
})
@KLDigitalTwin(code = "AIAgent", name = "通用智能体", description = "通用智能体")
public class AIAgent extends DigitalTwin {

    String systemPrompt;
    String nextStepPrompt;

    // key: userId value: 对话记忆
    HashMap<String, Memory> memoryMap = new HashMap<>();
    private static final TSDBPersistence tsdbPersistence = SpringContextUtil.getBean(TSDBPersistence.class);
    private static final LLMChatMapper llmChatMapper = SpringContextUtil.getBean(LLMChatMapper.class);
    private final SnowflakeIdWorker idWorker = new SnowflakeIdWorker(1, 3);

    private boolean think(String sessionId, Memory memory) {
        String entityCode = ThreadLocalUtil.getEntityCode();
        // 调用实体数据接口
        String entityData = "";
        String llmCode = "";
        DigitalSystem<?> llmDigitalSystem = DigitalSystemManager.getInstance().getEntity(llmCode);
        if (llmDigitalSystem == null) {
            return false;
        }
        List<QASingle> qaSingles = memory.getQASingles(sessionId);
        String content = JSON.toJSONString(qaSingles);
        Object llmResponse = null;
        try {
            KVCollection params = new KVCollection();
            params.setStringValue("content", content);
            llmResponse = llmDigitalSystem.executeService("chatNoStream", params);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        QASingle qaSingle = new QASingle();
        qaSingle.addMessage(new Message().setRole("assistant").setContent(llmResponse.toString()));
        memory.addQA(sessionId, qaSingle);
        return true;
    }

    private String act() {
        // 根据记忆判断规划迭代是否生成了工具调用信息


        return null;
    }

    private boolean isStuck() {
        return false;
    }

    @KLServiceDefinition(code = "executeTask", name = "回复用户提问", description = "回复用户提问")
    @KLServiceResult(code = "result", name = "任务执行结果", description = "任务执行结果", dataType = "STREAM")
    public Flux<String> executeTask(
            @KLServiceParameter(code = "task", name = "用户问题", description = "用户问题", dataType = "STRING", extraInfos = {"isRequired:true"}) String task,
            @KLServiceParameter(code = "userId", name = "用户id", description = "用户id", dataType = "STRING", extraInfos = {"isRequired:true"}) String userId,
            @KLServiceParameter(code = "sessionId", name = "会话id", description = "会话id", dataType = "STRING", extraInfos = {"isRequired:true"}) String sessionId) {
        log.info("执行任务:{}", task);

        try {
//            if (AgentState.IDLE.getCode().equals(getStatus())){
//                return Flux.just("智能体状态非空闲，请稍后再试");
//            }

            // 将用户提问保存至记忆（user）
            String metric = "AIAgent_"+userId+"_"+sessionId;
            Memory memory = memoryMap.computeIfAbsent(userId, k -> new Memory());
            // 获取缓存中的记忆
            List<QASingle> memoryList = memory.getQASingles(sessionId, metric, tsdbPersistence);
            // 组建提问
            QASingle qaSingle = new QASingle();
            qaSingle.addMessage(new Message().setRole("user").setContent(task));

            String message = qaSingle.toJson();
            // 请求LLM提问
            String response = "";
            // 提取LLM的回复 qaSingle.addMessage(new Message().setRole("assistant").setFunctionCall(response));
            message = qaSingle.toJson();
            // 继续提问LLM
            response = "";
            // 封装回复 qaSingle.addMessage(new Message().setRole("function").setName("get_current_weather").setContent(response));
            message = qaSingle.toJson();

            Integer currentStep = 0;

            AgentState currentState = AgentState.RUNNING;
            while (currentStep < 20 && currentState != AgentState.FINISHED){

                currentStep++;

                if (think(sessionId, memory)){
                    act();
                }

            }

            // 一直提问，直到结束
            memoryList.add(qaSingle);
            // openTSDB 存储
            TSDBLlmSaveDto t = new TSDBLlmSaveDto();
            t.setSessionId(metric);
            t.setContent(message);
            tsdbPersistence.saveLlmChatHistory(t);

            // 会话列表
            LLMChat llmChat = llmChatMapper.getLLMChatByUserAndSessionId(userId, sessionId);
            if(llmChat == null){
                llmChat = new LLMChat();
                DateTime dateTime = DateUtil.date();
                llmChat.setId(idWorker.nextId()+"").setUserId(userId).setSessionId(sessionId)
                        .setChatName(task.substring(0, Math.min(task.length(), 50))).setChatContent(qaSingle.generateSummary())
                        .setCreateTime(dateTime).setUpdateTime(dateTime);
                llmChatMapper.insert(llmChat);
            }

        } catch (Exception e) {
            log.error("执行任务失败:{}", e.getMessage());
        }


        return null;
    }


}
