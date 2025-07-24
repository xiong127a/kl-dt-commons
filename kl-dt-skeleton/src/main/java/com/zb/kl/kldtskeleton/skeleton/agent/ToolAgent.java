package com.zb.kl.kldtskeleton.skeleton.agent;

import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntityConfig;
import com.zb.kl.kldtmetadata.metadata.annotations.*;
import com.zb.kl.kldtskeleton.aitools.utils.PlanningToolUtils;
import com.zb.kl.kldtskeleton.entity.AgentState;
import com.zb.kl.kldtskeleton.entity.LocalStoreInfo;
import com.zb.kl.kldtskeleton.llm.Message;
import com.zb.kl.kldtskeleton.llm.tool.Memory;
import com.zb.kl.kldtskeleton.llm.tool.QASingle;
import com.zb.kl.kldtskeleton.llm.tool.ToolCall;
import com.zb.kl.kldtskeleton.managers.AiToolsManager;
import com.zb.kl.kldtskeleton.service.IPlanAbleAgent;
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

import java.util.*;

/**
 * 工具智能体
 */
@Slf4j
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
@KLConfigurationTables(definitions = {
        @KLConfigurationTable(code = "toolList", name = "工具集合", description = "当前智能体可用的工具集合", hidden = false, multiRow = false, order = 1, items = {
                @KLFieldDefinition(code = "toolCodeArray", name = "工具编码集合", dataType = "JSON", description = "当前智能体可用的工具编码集合", ordinal = 1)
        }),
        @KLConfigurationTable(code = "reAct", name = "reAct配置", description = "reAct配置", order = 3, items = {
                @KLFieldDefinition(code = "maxSteps", name = "反思最大执行次数", dataType = "STRING", description = "反思最大执行次数", ordinal = 2),
                @KLFieldDefinition(code = "userPrompt", name = "反思提示词", dataType = "STRING", description = "反思提示词", ordinal = 2)
        })
})
@KLDigitalTwin(code = "ToolAgent", name = "工具智能体", description = "工具智能体")
public class ToolAgent extends AIAgent implements IReActAbleAgent, IPlanAbleAgent {

    private String name = "toolcall";
    private String description = "an agent that can execute tool calls";
    private String system_prompt;
    //private ToolCollection available_tools; // 默认添加CreateChatCompletion和Terminate
    private String tool_choices = "auto"; // 可选值为：none、auto、required
    private List<String> special_tool_names; // 默认["Terminate"]
    private List<ToolCall> tool_calls;
    private int max_steps = 30; // 默认 30
    private int current_step; // 默认 0
    //    private static final int MAX_STEPS = 30;// 默认 30
    private static final String STEP_FORMAT = "执行步骤 %d/%d\\n";
    private static final String STUCK_PROMPT = "Observed duplicate responses. Consider new strategies and avoid repeating ineffective paths already attempted.\\n";
    private final AiToolsManager aiToolsManager = AiToolsManager.getInstance();

    @Override
    public boolean cancelTask(
            @KLServiceParameter(code = "task", name = "用户问题", description = "用户问题", dataType = "STRING", extraInfos = {"isRequired:true"}) String task,
            @KLServiceParameter(code = "sessionId", name = "会话id", description = "会话id", dataType = "STRING", extraInfos = {"isRequired:true"}) String sessionId) {
        log.info("取消任务: {} {}", task, sessionId);

        String threadId = super.sessioThreadMap.get(sessionId);
        if (null != threadId) {
            super.threadCancelMap.put(threadId, true);
        }
        super.setAgentState(AgentState.IDLE);
        return true;
    }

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

            DigitalTwinEntityConfig configuration = entityConfigMapper.getByEntityCode(storeInfo.getEntityCode());
            if (configuration == null || StringUtils.isBlank(configuration.getConfigInfo())) {
                return interruptExecutionReturn(eventSink, "executeTask llmConfiguration is null\\n", sessionId);
            }
            JSONObject settingInfo = new JSONObject(configuration.getConfigInfo());

            eventSink.tryEmitNext("开始处理您的任务...\\n");
            final LocalStoreInfo localStoreInfo = ThreadLocalUtil.getLocalStoreInfo();
            executorService.execute(() -> {

                this.sessioThreadMap.put(sessionId, String.valueOf(Thread.currentThread().getId()));
                ThreadLocalUtil.setLocalStoreInfo(localStoreInfo);

                if (Boolean.TRUE.equals(withPlan)) {
                    SpringContextUtil.getBean(PlanningToolUtils.class)
                            .execute(task, userId, sessionId, settingInfo, eventSink, this);
                } else {
                    reActAndSaveSession(task, userId, sessionId, settingInfo, eventSink, false);
                }
            });

            return eventSink.asFlux();
        } catch (Exception e) {
            log.error("组装工具信息、记忆信息失败", e);
            return interruptExecutionReturn(eventSink, "组装工具信息、记忆信息失败\\n", sessionId);
        }
    }

    public void reActAndSaveSession(String task, String userId, String sessionId, JSONObject settingInfo, Sinks.Many<String> eventSink, boolean withPlan) {
        // VLLM数据源
        if (!settingInfo.has("datasource") || !settingInfo.getJSONArray("datasource").getJSONObject(0).has("vllmDatasource")) {
            log.error("请先配置该实体[{}]数据源实例", ThreadLocalUtil.getEntityCode());
            throw StatusCodeException.error(StatusCode.E_NOT_FOUND, String.format("请先配置该实体[%s]数据源实例 ", ThreadLocalUtil.getEntityCode()));
        }

        List<QASingle> finalMemoryList = new ArrayList<>();
        List<QASingle> cacheMemoryList = new ArrayList<>();
        try {
            Memory memory = memoryMap.computeIfAbsent(userId, k -> new Memory());
            finalMemoryList = memory.getQASingles(sessionId, tsdbPersistence);

            //最多保留最后 cacheMemoryCount 条的记忆
            int finalMemoryCount = finalMemoryList.size();
            int cacheMemoryCount = 5;
            if (finalMemoryCount > cacheMemoryCount) {
                cacheMemoryList = finalMemoryList.subList(finalMemoryCount-cacheMemoryCount, finalMemoryCount);
            } else {
                cacheMemoryList.addAll(finalMemoryList);
            }
        } catch (Exception e) {
            log.error("读取会话失败", e);
        }

        List<QASingle> requestMemoryList = new ArrayList<>();
        try {
            requestMemoryList = reAct(task, settingInfo, eventSink, userId, withPlan, sessionId, cacheMemoryList);
            String threadId = this.sessioThreadMap.remove(sessionId);
            if (null != threadId) {
                this.threadCancelMap.remove(threadId);
            }
        } catch (Exception e) {
            log.error("reAct出错", e);
            interruptExecutionReturn(eventSink, "reAct出错\\n", sessionId);
        }

        try {
            finalMemoryList.addAll(requestMemoryList);
            saveSession(task, userId, sessionId, finalMemoryList);
        } catch (Exception e) {
            log.error("保存会话失败", e);
        }
    }

    public Flux<String> executeTaskWithPlan(String task, String userId, String sessionId) {
        log.info("带规划执行任务:{}", task);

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

            DigitalTwinEntityConfig configuration = entityConfigMapper.getByEntityCode(storeInfo.getEntityCode());
            if (configuration == null || StringUtils.isBlank(configuration.getConfigInfo())) {
                return interruptExecutionReturn(eventSink, "executeTask llmConfiguration is null\\n", sessionId);
            }
            JSONObject settingInfo = new JSONObject(configuration.getConfigInfo());

            // 获取缓存中的记忆
            Memory memory = memoryMap.computeIfAbsent(userId, k -> new Memory());
            eventSink.tryEmitNext("开始处理您的任务...\\n");

            final LocalStoreInfo localStoreInfo = ThreadLocalUtil.getLocalStoreInfo();
            executorService.execute(() -> {
                ThreadLocalUtil.setLocalStoreInfo(localStoreInfo);
                SpringContextUtil.getBean(PlanningToolUtils.class)
                        .execute(task, userId, sessionId, settingInfo, eventSink, this);
            });

            return eventSink.asFlux();
        } catch (Exception e) {
            log.error("组装工具信息、记忆信息失败", e);
            return interruptExecutionReturn(eventSink, "组装工具信息、记忆信息失败\\n", sessionId);
        }
    }

    public boolean getCurrentThreadCancelState() {
        return super.threadCancelMap.getOrDefault(String.valueOf(Thread.currentThread().getId()), false);
    }

    private List<QASingle> reAct(String task, JSONObject settingInfo, Sinks.Many<String> eventSink, String userId, boolean withPlan, String sessionId, List<QASingle> cacheMemoryList) {
        List<QASingle> requestMemoryList = new ArrayList<>();
        requestMemoryList.addAll(cacheMemoryList);

        int currentStep = 0;
        QASingle qaSingle = null;
        setAgentState(AgentState.RUNNING);
        Message userPromptMessage = null;
        int steps = 2;
        if (settingInfo.has("reAct")) {
            JSONObject reAct = settingInfo.getJSONArray("reAct").getJSONObject(0);
            if (reAct.has("userPrompt")) {
                userPromptMessage = new Message().setRole("user").setContent(reAct.getString("userPrompt"));
            }
            if (reAct.has("maxSteps")) {
                steps = reAct.getInt("maxSteps") + 1;
            }
        }

        try {
            while (currentStep < steps && !AgentState.FINISHED.equals(getAgentState()) &&
                    !super.threadCancelMap.getOrDefault(String.valueOf(Thread.currentThread().getId()), false)) {
                qaSingle = new QASingle();
                try {

                    if (currentStep == 0) {
                        qaSingle.addMessage(new Message().setRole("user").setContent(task));
                    }
                    if (null != eventSink && !withPlan) {
                        eventSink.tryEmitNext(String.format(STEP_FORMAT, currentStep + 1, steps));
                    }
                    step(task, eventSink, qaSingle, requestMemoryList, settingInfo, userPromptMessage, userId, this, sessionId);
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
                Message message = updateNextStepMessage(qaSingle, userPromptMessage);
                if (message != null) {
                    userPromptMessage = message;
                }
                requestMemoryList.add(qaSingle);
                currentStep++;
            }
        } finally {
            handleCompletion(eventSink, currentStep, withPlan, steps, qaSingle);
        }
        return requestMemoryList;
    }

    private Message updateNextStepMessage(QASingle qa, Message nextStepMessage) {
        if (isStuck(qa) && null != nextStepMessage) {
            return new Message().setRole("user").setContent(STUCK_PROMPT + nextStepMessage.getContent());
        }
        return null;
    }

    private void handleCompletion(Sinks.Many<String> sink, int currentStep, boolean withPlan, int steps, QASingle qaSingle) {
        if (currentStep >= steps) {
            log.warn("达到最大规划次数，使用最后一次的工具执行结果作为最终结果返回");
            if (!qaSingle.getLastMessage().getContent().isEmpty()) {
                if (null != sink) sink.tryEmitNext(qaSingle.getLastMessage().getContent() + "\\n");
                ThreadLocalUtil.setExtraInfo("result", qaSingle.getLastMessage().getContent());
            } else {
                if (null != sink) sink.tryEmitNext("达到最大规划次数，不再反思执行\\n");
                ThreadLocalUtil.setExtraInfo("result", "达到最大规划次数，不再反思执行");
            }
        }

        if (null != sink && !withPlan) {
            String threadId = String.valueOf(Thread.currentThread().getId());
            if (super.threadCancelMap.getOrDefault(threadId, false)) {
                sink.tryEmitNext("任务已取消。\\n");
                super.threadCancelMap.remove(threadId);
            } else {
                sink.tryEmitNext("任务处理结束。\\n");
            }
        }

        setAgentState(AgentState.IDLE);
        if (null != sink && !withPlan) sink.tryEmitComplete();
    }

    private boolean shouldTerminate(QASingle qa, List<QASingle> requestMemoryList) {
        return requestMemoryList.contains(qa) || AgentState.FINISHED.equals(getAgentState());
    }

    @Override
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

        DigitalTwinEntityConfig configuration = entityConfigMapper.getByEntityCode(storeInfo.getEntityCode());
        if (configuration == null || StringUtils.isBlank(configuration.getConfigInfo())) {
            log.error("实体[entityCode={}]配置表信息为空，请检查程序", ThreadLocalUtil.getEntityCode());
            return Mono.just(String.format("实体[entityCode=%s]配置表信息为空，请检查程序", ThreadLocalUtil.getEntityCode()));
        }

        try {
            JSONObject settingInfo = new JSONObject(configuration.getConfigInfo());
            this.sessioThreadMap.put(sessionId, String.valueOf(Thread.currentThread().getId()));

            reActAndSaveSession(task, userId, sessionId, settingInfo, null, false);
        } catch (Exception e) {
            log.error("reAct出错", e);
            this.sessioThreadMap.remove(sessionId);
            return Mono.just("reAct出错");
        }


        String result;
        if (null != ThreadLocalUtil.getExtraInfo("result")) {
            result = (String) ThreadLocalUtil.getExtraInfo("result");
        } else {
            result = "execute successful!";
        }

        log.info("任务执行结束[result={}]", result);
        this.sessioThreadMap.remove(sessionId);
        return Mono.just(Objects.requireNonNull(result));
    }

    public void buildAndReturn(QASingle qaSingle, Sinks.Many<String> eventSink) {
        String content = Optional.ofNullable(qaSingle.getLastMessage())
                .map(Message::getContent)
                .orElse("");
        if (!content.isEmpty()) {
            // 如果大模型建议停止时，think时已经给前端返回了数据
            /*if (null != eventSink)
                eventSink.tryEmitNext(content.replace("\n</think>\n\n", "\n</think>\n").replace("\n", "\\n") + "\\n");*/
            buildResult(content, null);
        }
    }

    public void buildAndReturn(QASingle qaSingle, Sinks.Many<String> eventSink, String formatResult) {
        String content = Optional.ofNullable(qaSingle.getLastMessage())
                .map(Message::getContent)
                .orElse("");
        if (!content.isEmpty()) {
            String replaced = content.replace("\n</think>\n\n", "\n</think>\n").replace("\n", "\\n");
            if (null != eventSink)
                eventSink.tryEmitNext(replaced + "\\n");
            buildResult(content, formatResult);
        }
    }

    private static void buildResult(String content, String formatResult) {
        String[] split = content.split("\n</think>\n\n");
        if (split.length > 1) {
            log.warn("构建任务处理最后结果{}", split[1]);
            String replaced = split[1].replace("\n", "\\n");
            ThreadLocalUtil.setExtraInfo("result", replaced);
        } else {
            // 调用终结工具时，没有返回结果，则取上一次工具执行结果作为最终结果
            log.warn("构建任务处理最后结果{}", formatResult);
            ThreadLocalUtil.setExtraInfo("result", formatResult);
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