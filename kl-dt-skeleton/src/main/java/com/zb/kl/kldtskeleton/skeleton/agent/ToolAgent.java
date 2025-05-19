package com.zb.kl.kldtskeleton.skeleton.agent;

import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtcommons.entity.LLMConfiguration;
import com.zb.kl.kldtmetadata.metadata.annotations.*;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtskeleton.aitools.utils.PlanningToolUtils;
import com.zb.kl.kldtskeleton.entity.AgentState;
import com.zb.kl.kldtskeleton.entity.LocalStoreInfo;
import com.zb.kl.kldtskeleton.llm.Message;
import com.zb.kl.kldtskeleton.llm.tool.Memory;
import com.zb.kl.kldtskeleton.llm.tool.QASingle;
import com.zb.kl.kldtskeleton.llm.tool.ToolCall;
import com.zb.kl.kldtskeleton.managers.AiToolsManager;
import com.zb.kl.kldtskeleton.service.IReActAbleAgent;
import com.zb.kl.kldtskeleton.utils.SpringContextUtil;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import lombok.AccessLevel;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONObject;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 工具智能体
 */
@Slf4j
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
@KLConfigurationTables(definitions = {
        @KLConfigurationTable(code = "prompt", name = "提示词", description = "提示词", hidden = false, multiRow = false, order = 0, items = {
                @KLFieldDefinition(code = "systemPrompt", name = "系统提示词", dataType = "STRING", description = "系统提示词", ordinal = 1),
                @KLFieldDefinition(code = "userPrompt", name = "用户提示词", dataType = "STRING", description = "用户提示词", ordinal = 2)
        }),
        @KLConfigurationTable(code = "datasource", name = "大模型", description = "大模型", hidden = false, multiRow = false, order = 1, items = {
                @KLFieldDefinition(code = "vllmDatasource", name = "VLLM数据源", dataType = "STRING", description = "VLLM数据源", ordinal = 1)
        }),
        @KLConfigurationTable(code = "toolList", name = "工具集合", description = "当前智能体可用的工具集合", hidden = false, multiRow = false, order = 2, items = {
                @KLFieldDefinition(code = "toolCodeArray", name = "工具编码集合", dataType = "STRING_ARRAY", description = "当前智能体可用的工具编码集合", ordinal = 1)
        })
})
@KLDigitalTwin(code = "ToolAgent", name = "ToolAgent", description = "工具智能体")
public class ToolAgent extends NewAiAgent implements IReActAbleAgent {

    private String name = "toolcall";
    private String description = "an agent that can execute tool calls";
    private String system_prompt;
    //private ToolCollection available_tools; // 默认添加CreateChatCompletion和Terminate
    private String tool_choices = "auto"; // 可选值为：none、auto、required
    private List<String> special_tool_names; // 默认["Terminate"]
    private List<ToolCall> tool_calls;
    private int max_steps = 30; // 默认 30
    private int current_step; // 默认 0
    private static final int MAX_STEPS = 30;// 默认 30
    private static final String STEP_FORMAT = "执行步骤 %d/%d\\n";
    private static final String STUCK_PROMPT = "Observed duplicate responses. Consider new strategies and avoid repeating ineffective paths already attempted.\\n";
    private final AiToolsManager aiToolsManager = AiToolsManager.getInstance();

    @KLServiceDefinition(code = "cancelTask", name = "取消任务", description = "取消任务")
    @KLServiceResult(code = "result", name = "任务执行结果", description = "任务执行结果", dataType = "STREAM")
    public boolean cancelTask(
            @KLServiceParameter(code = "taskId", name = "任务id", description = "任务id", dataType = "STRING", extraInfos = {"isRequired:true"}) String taskId,
            @KLServiceParameter(code = "task", name = "用户问题", description = "用户问题", dataType = "STRING", extraInfos = {"isRequired:true"}) String task,
            @KLServiceParameter(code = "userId", name = "用户id", description = "用户id", dataType = "STRING", extraInfos = {"isRequired:true"}) String userId,
            @KLServiceParameter(code = "sessionId", name = "会话id", description = "会话id", dataType = "STRING", extraInfos = {"isRequired:true"}) String sessionId) {
        log.info("取消任务:{} {} {} {}", taskId, task, userId, sessionId);

        String treadId = super.sessioThreadMap.get(sessionId);
        if (null != treadId) {
            super.threadCancelMap.put(treadId, true);
        }
        super.setAgentState(AgentState.IDLE);
        return true;
    }

    @KLServiceDefinition(code = "executeTask", name = "流式回复用户提问", description = "流式回复用户提问")
    @KLServiceResult(code = "result", name = "任务执行结果", description = "任务执行结果", dataType = "STREAM")
    public Flux<String> executeTask(
            @KLServiceParameter(code = "task", name = "用户问题", description = "用户问题", dataType = "STRING", extraInfos = {"isRequired:true"}) String task,
            @KLServiceParameter(code = "userId", name = "用户id", description = "用户id", dataType = "STRING", extraInfos = {"isRequired:true"}) String userId,
            @KLServiceParameter(code = "sessionId", name = "会话id", description = "会话id", dataType = "STRING", extraInfos = {"isRequired:true"}) String sessionId) {
        log.info("执行任务:{}", task);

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
                interruptExecutionReturn(eventSink, "executeTask LocalStoreInfo is null\\n", sessionId);
                return eventSink.asFlux();
            }

            LLMConfiguration llmConfiguration = llmConfigurationMapper.getConfigurationByEntityCode(storeInfo.getEntityCode());
            if (llmConfiguration == null || StringUtils.isBlank(llmConfiguration.getSettingInfo())) {
                interruptExecutionReturn(eventSink, "executeTask llmConfiguration is null\\n", sessionId);
                return eventSink.asFlux();
            }
            DataSet settingInfo = DataSet.fromJSON(new JSONObject(llmConfiguration.getSettingInfo()));

            eventSink.tryEmitNext("开始处理您的任务...\\n");
            final LocalStoreInfo localStoreInfo = ThreadLocalUtil.getLocalStoreInfo();
            executorService.execute(() -> {
                this.sessioThreadMap.put(sessionId, String.valueOf(Thread.currentThread().getId()));
                List<QASingle> requestMemoryList = new ArrayList<>();
                try {
                    ThreadLocalUtil.setLocalStoreInfo(localStoreInfo);
                    requestMemoryList = reAct(task, settingInfo, eventSink, userId);
                    String threadId = this.sessioThreadMap.remove(sessionId);
                    if (null != threadId) {
                        this.threadCancelMap.remove(threadId);
                    }
                } catch (Exception e) {
                    log.error("reAct出错", e);
                    interruptExecutionReturn(eventSink, "reAct出错\\n", sessionId);
                }

                try {
                    // 获取缓存中的记忆
                    Memory memory = memoryMap.computeIfAbsent(userId, k -> new Memory());
                    List<QASingle> finalMemoryList = memory.getQASingles(sessionId, tsdbPersistence);
                    finalMemoryList.addAll(requestMemoryList);
                    saveSession(task, userId, sessionId, finalMemoryList);
                } catch (Exception e) {
                    log.error("保存会话失败", e);
                }
            });

            return eventSink.asFlux();
        } catch (Exception e) {
            log.error("组装工具信息、记忆信息失败", e);
            interruptExecutionReturn(eventSink, "组装工具信息、记忆信息失败\\n", sessionId);
            return eventSink.asFlux();
        }
    }

    @KLServiceDefinition(code = "executeTaskWithPlan", name = "带规划的执行任务", description = "带规划的执行任务")
    @KLServiceResult(code = "result", name = "任务执行结果", description = "任务执行结果", dataType = "STREAM")
    public Flux<String> executeTaskWithPlan(@KLServiceParameter(code = "task", name = "用户问题", description = "用户问题", dataType = "STRING", extraInfos = {"isRequired:true"}) String task,
                                            @KLServiceParameter(code = "userId", name = "用户id", description = "用户id", dataType = "STRING", extraInfos = {"isRequired:true"}) String userId,
                                            @KLServiceParameter(code = "sessionId", name = "会话id", description = "会话id", dataType = "STRING", extraInfos = {"isRequired:true"}) String sessionId) {
        log.info("执行任务:{}", task);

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
                interruptExecutionReturn(eventSink, "executeTask LocalStoreInfo is null\\n", sessionId);
                return eventSink.asFlux();
            }

            LLMConfiguration llmConfiguration = llmConfigurationMapper.getConfigurationByEntityCode(storeInfo.getEntityCode());
            if (llmConfiguration == null || StringUtils.isBlank(llmConfiguration.getSettingInfo())) {
                interruptExecutionReturn(eventSink, "executeTask llmConfiguration is null\\n", sessionId);
                return eventSink.asFlux();
            }
            DataSet settingInfo = DataSet.fromJSON(new JSONObject(llmConfiguration.getSettingInfo()));
            /*
             * 生成大模型function call的tools定义
             *
             * toolCodesMap:工具code,结构为：
             * {
             * 	"internalTools":["123", "6456"],//内置工具code集合
             * 	"customTools":["gfdsgger5435", "5435435435bfggsg"]//自定义工具code集合
             *    }
             */
            List<Map<String, Object>> toolsList = generateFunctionCallTools(settingInfo, userId);

            // 获取缓存中的记忆
            Memory memory = memoryMap.computeIfAbsent(userId, k -> new Memory());
            List<QASingle> finalMemoryList = memory.getQASingles(sessionId, tsdbPersistence);
            eventSink.tryEmitNext("开始处理您的任务...\\n");

            final LocalStoreInfo localStoreInfo = ThreadLocalUtil.getLocalStoreInfo();
            executorService.execute(() -> {
                ThreadLocalUtil.setLocalStoreInfo(localStoreInfo);
                SpringContextUtil.getBean(PlanningToolUtils.class)
                        .execute(task, userId, sessionId, settingInfo, toolsList, eventSink, finalMemoryList, this);
            });

            return eventSink.asFlux();
        } catch (Exception e) {
            log.error("组装工具信息、记忆信息失败", e);
            interruptExecutionReturn(eventSink, "组装工具信息、记忆信息失败\\n", sessionId);
            return eventSink.asFlux();
        }
    }

    public boolean getCurrentThreadCancelState() {
        return super.threadCancelMap.getOrDefault(String.valueOf(Thread.currentThread().getId()), false);
    }

    private List<QASingle> reAct(String task, DataSet settingInfo, Sinks.Many<String> eventSink, String userId) {
        List<QASingle> requestMemoryList = new ArrayList<>();
        int currentStep = 0;
        QASingle qaSingle;
        setAgentState(AgentState.RUNNING);
        Message nextStepPrompt = createMessage("user", settingInfo, "nextStepPrompt");
        try {
            while (currentStep < MAX_STEPS && !AgentState.FINISHED.equals(getAgentState()) && !super.threadCancelMap.getOrDefault(String.valueOf(Thread.currentThread().getId()), false)) {
                qaSingle = new QASingle();
                try {

                    if (currentStep == 0) {
                        qaSingle.addMessage(new Message().setRole("user").setContent(task));
                    }
                    if (null != eventSink)
                        eventSink.tryEmitNext(String.format(STEP_FORMAT, currentStep + 1, MAX_STEPS));
                    step(eventSink, qaSingle, requestMemoryList, settingInfo, nextStepPrompt, userId, this);
                } catch (Exception e) {
                    log.error("Step execution failed", e);
                    if (null != eventSink) {
                        eventSink.tryEmitNext("步骤执行异常: " + e.getMessage());
                        break;
                    }
                    throw StatusCodeException.error(StatusCode.E_INTERNAL_ERROR, "Step execution failed");
                }

                if (shouldTerminate(qaSingle, requestMemoryList)) {
                    requestMemoryList.add(qaSingle);
                    break;
                }
                Message message = updateNextStepMessage(qaSingle, nextStepPrompt.getContent());
                if (message != null) {
                    nextStepPrompt = message;
                }
                requestMemoryList.add(qaSingle);
                currentStep++;
            }
        } finally {
            handleCompletion(eventSink, currentStep);
        }
        return requestMemoryList;
    }

    private Message updateNextStepMessage(QASingle qa, String nextStepPrompt) {
        if (isStuck(qa)) {
            return new Message().setRole("user").setContent(STUCK_PROMPT + nextStepPrompt);
        }
        return null;
    }

    private void handleCompletion(Sinks.Many<String> sink, int steps) {
        if (steps >= MAX_STEPS) {
            if (null != sink) sink.tryEmitNext("最多规划" + MAX_STEPS + "次\\n");
            log.warn("达到最大规划次数");
        }

        if (null != sink) {
            String threadId = String.valueOf(Thread.currentThread().getId());
            if (super.threadCancelMap.getOrDefault(threadId, false)) {
                sink.tryEmitNext("任务已取消。\\n");
                super.threadCancelMap.remove(threadId);
            } else {
                sink.tryEmitNext("任务处理结束。\\n");
            }
        }

        setAgentState(AgentState.IDLE);
        if (null != sink) sink.tryEmitComplete();
    }

    private boolean shouldTerminate(QASingle qa, List<QASingle> requestMemoryList) {
        return requestMemoryList.contains(qa) || AgentState.FINISHED.equals(getAgentState());
    }

    @KLServiceDefinition(code = "executeTaskBlock", name = "阻塞回复用户提问", description = "阻塞回复用户提问")
    @KLServiceResult(code = "result", name = "任务执行结果", description = "任务执行结果", dataType = "MONO")
    public Mono<String> executeTaskBlock(
            @KLServiceParameter(code = "task", name = "用户问题", description = "用户问题", dataType = "STRING", extraInfos = {"isRequired:true"}) String task,
            @KLServiceParameter(code = "userId", name = "用户id", description = "用户id", dataType = "STRING", extraInfos = {"isRequired:true"}) String userId,
            @KLServiceParameter(code = "sessionId", name = "会话id", description = "会话id", dataType = "STRING", extraInfos = {"isRequired:true"}) String sessionId) {
        log.info("执行任务:{}", task);

        if (!AgentState.IDLE.equals(getAgentState())) {
            log.error("AiAgent状态非空闲，请稍后再试");
            return Mono.just("AiAgent状态非空闲，请稍后再试");
        }

        LocalStoreInfo storeInfo = ThreadLocalUtil.getLocalStoreInfo();
        if (storeInfo == null) {
            log.error("线程工具中未存储实体信息，请检查程序");
            return Mono.just("线程工具中未存储实体信息，请检查程序");
        }

        LLMConfiguration llmConfiguration = llmConfigurationMapper.getConfigurationByEntityCode(storeInfo.getEntityCode());
        if (llmConfiguration == null || StringUtils.isBlank(llmConfiguration.getSettingInfo())) {
            log.error("实体[entityCode={}]配置表信息为空，请检查程序", ThreadLocalUtil.getEntityCode());
            return Mono.just(String.format("实体[entityCode=%s]配置表信息为空，请检查程序", ThreadLocalUtil.getEntityCode()));
        }

        List<QASingle> requestMemoryList;
        try {
            DataSet settingInfo = DataSet.fromJSON(new JSONObject(llmConfiguration.getSettingInfo()));

            this.sessioThreadMap.put(sessionId, String.valueOf(Thread.currentThread().getId()));
            requestMemoryList = reAct(task, settingInfo, null, sessionId);
        } catch (Exception e) {
            log.error("reAct出错", e);
            this.sessioThreadMap.remove(sessionId);
            return null;
        }

        try {
            // 获取缓存中的记忆
            Memory memory = memoryMap.computeIfAbsent(userId, k -> new Memory());
            List<QASingle> finalMemoryList = memory.getQASingles(sessionId, tsdbPersistence);
            finalMemoryList.addAll(requestMemoryList);
            saveSession(task, userId, sessionId, finalMemoryList);
        } catch (Exception e) {
            log.error("保存会话失败", e);
            return Mono.just("保存会话失败");
        }

        String result = "";
        if (null != ThreadLocalUtil.getExtraInfo("result")) {
            result = (String) ThreadLocalUtil.getExtraInfo("result");
        } else {
            result = "execute successful!";
        }

        log.info("任务执行结束[result={}]", result);
        this.sessioThreadMap.remove(sessionId);
        return Mono.just(result);
    }

    public void buildAndReturn(QASingle qaSingle, Sinks.Many<String> eventSink) {
        String content = Optional.ofNullable(qaSingle.getLastMessage())
                .map(Message::getContent)
                .orElse("");
        if (!content.isEmpty()) {
            if (null != eventSink)
                eventSink.tryEmitNext(content.replace("\n</think>\n\n", "\n</think>\n").replace("\n", "\\n") + "\\n");
            buildResult(content);
        }
    }

    private static void buildResult(String content) {
        String[] split = content.split("\n</think>\n\n");
        log.warn("构建任务处理最后结果{}", content);
        if (split.length > 1) {
            String replaced = split[1].replace("\n", "\\n");
            ThreadLocalUtil.setExtraInfo("result", replaced);
        }
    }

    /**
     * 执行工具命令
     * @param command
     * @return
     */
    public String execute_tool(ToolCall command) {
        return null;
    }

    /**
     * 根据工具定义生成工具
     * @param definition
     * @return
     */
    /*public BaseTool generateTool(ToolDefinition definition) {
        return null;
    }*/

    /**
     * 处理特殊工具
     * @param name
     * @param result
     * @param otherArgs
     */
    private void _handle_special_tool(String name, Object result, Map<String, Object> otherArgs) {
    }

    /**
     * 判断是否为特殊工具
     * @param name
     * @return
     */
    private boolean _is_special_tool(String name) {
        return false;
    }

    /**
     * 判断是否应该结束执行
     * @param args
     * @return
     */
    private static boolean _should_finish_execution(Map<String, Object> args) {
        return false;
    }
}