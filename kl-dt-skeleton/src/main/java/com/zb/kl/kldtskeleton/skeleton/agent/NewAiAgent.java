package com.zb.kl.kldtskeleton.skeleton.agent;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtcommons.entity.LLMChat;
import com.zb.kl.kldtcommons.entity.LLMConfiguration;
import com.zb.kl.kldtcommons.utils.SnowflakeIdWorker;
import com.zb.kl.kldtmetadata.a2a.domain.entity.AgentCard;
import com.zb.kl.kldtmetadata.a2a.domain.entity.PushNotificationConfig;
import com.zb.kl.kldtmetadata.a2a.domain.entity.Task;
import com.zb.kl.kldtmetadata.metadata.annotations.*;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.basictypes.IBasicType;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtmetadata.utils.JSONUtilities;
import com.zb.kl.kldtppp.entity.dto.TSDBLlmSaveDto;
import com.zb.kl.kldtppp.tsdb.TSDBPersistence;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystem;
import com.zb.kl.kldtskeleton.entity.AgentState;
import com.zb.kl.kldtskeleton.entity.LocalStoreInfo;
import com.zb.kl.kldtskeleton.llm.Message;
import com.zb.kl.kldtskeleton.llm.tool.Memory;
import com.zb.kl.kldtskeleton.llm.tool.QASingle;
import com.zb.kl.kldtskeleton.managers.DigitalSystemManager;
import com.zb.kl.kldtskeleton.mapper.LLMChatMapper;
import com.zb.kl.kldtskeleton.mapper.LLMConfigurationMapper;
import com.zb.kl.kldtskeleton.service.IA2AServiceProvider;
import com.zb.kl.kldtskeleton.skeleton.DigitalTwin;
import com.zb.kl.kldtskeleton.utils.SpringContextUtil;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import io.modelcontextprotocol.spec.McpSchema;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONObject;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/**
 * @date 2025/4/28 16:26
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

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
        @KLConfigurationTable(code = "datasource", name = "MCP服务配置", description = "大模型", hidden = false, multiRow = false, order = 1, items = {
                @KLFieldDefinition(code = "vllmDatasource", name = "VLLM数据源", dataType = "STRING", description = "VLLM数据源", ordinal = 1)
        }),
})
@KLDigitalTwin(code = "NewAiAgent", name = "NewAiAgent", description = "通用智能体")
public class NewAiAgent extends DigitalTwin implements IA2AServiceProvider {
    String system_prompt;
    DigitalSystem<?> digitalSystem;
    // key: userId value: 对话记忆
    protected Map<String, Memory> memoryMap = new HashMap<>();
    private final ObjectMapper objectMapper = new ObjectMapper();
    @Setter
    @Getter
    AgentState agentState = AgentState.IDLE; // 默认IDLE
    // 会话id -> 线程id
    protected final Map<String, String> sessioThreadMap = new ConcurrentHashMap<>();
    // 线程id -> 任务取消状态
    protected final Map<String, Boolean> threadCancelMap = new ConcurrentHashMap<>();
    protected final ExecutorService executorService = Executors.newFixedThreadPool(10);
    // 雪花算法
    private final SnowflakeIdWorker idWorker = new SnowflakeIdWorker(1, 3);
    // llm配置信息
    protected static final LLMConfigurationMapper llmConfigurationMapper = SpringContextUtil.getBean(LLMConfigurationMapper.class);
    // 会话
    private static final LLMChatMapper llmChatMapper = SpringContextUtil.getBean(LLMChatMapper.class);
    // openTSDB
    protected static final TSDBPersistence tsdbPersistence = SpringContextUtil.getBean(TSDBPersistence.class);
    final String initializeReqBody = """
                {
                    "jsonrpc": "2.0",
                    "method": "initialize",
                    "id": "14f19ae0-0",
                    "params": {
                        "protocolVersion": "2024-11-05",
                        "capabilities": {},
                        "clientInfo": {
                            "name": "Java SDK MCP Client",
                            "version": "1.0.0"
                        }
                    }
                }
            """;

    final String notificationsReqBody = """
                {
                    "jsonrpc": "2.0",
                    "method": "notifications/initialized"
                }
            """;

    // 初始化LLM和Memory
    void initializeAgent() {

    }

    void updateMemory(String role, String content, Map<String, Object> otherArgs) {
    }

    @KLServiceDefinition(code = "cancelTask", name = "取消任务", description = "取消任务")
    @KLServiceResult(code = "result", name = "任务执行结果", description = "任务执行结果", dataType = "BOOLEAN")
    @Override
    public boolean cancelTask(
            @KLServiceParameter(code = "taskId", name = "任务id", description = "任务id", dataType = "STRING", extraInfos = {"isRequired:true"}) String taskId,
            @KLServiceParameter(code = "sessionId", name = "会话id", description = "会话id", dataType = "STRING", extraInfos = {"isRequired:true"}) String sessionId) {
        log.info("取消任务:{} {}", taskId, sessionId);

        String treadId = this.sessioThreadMap.get(sessionId);
        if (null != treadId) {
            this.threadCancelMap.put(treadId, true);
        }
        setAgentState(AgentState.IDLE);
        return true;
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

        // 获取缓存中的记忆
        Memory memory = memoryMap.computeIfAbsent(userId, k -> new Memory());
        List<QASingle> finalMemoryList = memory.getQASingles(sessionId, tsdbPersistence);
        QASingle qaSingle = new QASingle();
        qaSingle.addMessage(new Message().setContent(task).setRole("user"));
        try {
            DataSet settingInfo = DataSet.fromJSON(new JSONObject(llmConfiguration.getSettingInfo()));

            this.sessioThreadMap.put(sessionId, String.valueOf(Thread.currentThread().getId()));
            Object result = run(settingInfo, qaSingle);

            setAgentState(AgentState.IDLE);
            finalMemoryList.add(qaSingle);
            saveSession(task, userId, sessionId, finalMemoryList);
            if (result instanceof Boolean) {
                log.info("任务已取消 {}", task);
                return Mono.just("任务已取消");
            } else if (null != result) {
                return Mono.just(result.toString());
            }
            throw new RuntimeException("任务执行失败");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    protected void saveSession(String task, String userId, String sessionId, List<QASingle> finalMemoryList) throws JsonProcessingException {
        // openTSDB 存储
        TSDBLlmSaveDto t = new TSDBLlmSaveDto();
        // 将用户提问保存至记忆（user）
        t.setSessionId("llmChatHistory_" + sessionId.trim());
        t.setAbilityCode(ThreadLocalUtil.getAbilityCode());

        // 会话列表
        LLMChat llmChat = llmChatMapper.getLLMChatByUserAndSessionId(userId, sessionId);
        if (llmChat == null && !finalMemoryList.isEmpty()) {
            llmChat = new LLMChat();
            DateTime dateTime = DateUtil.date();
            llmChat.setId(idWorker.nextId() + "").setUserId(userId).setSessionId(sessionId)
                    .setChatName(task.substring(0, Math.min(task.length(), 50)))
                    .setChatContent(finalMemoryList.get(finalMemoryList.size() - 1).generateSummary())
                    .setEntityCode(ThreadLocalUtil.getEntityCode())
                    .setCreateTime(dateTime).setUpdateTime(dateTime);
            llmChatMapper.insert(llmChat);
            log.warn("记录会话{}", JSON.toJSONString(llmChat));
        }

        t.setContent(objectMapper.writeValueAsString(finalMemoryList));
        tsdbPersistence.saveLlmChatHistory(t);
    }

    @KLServiceDefinition(code = "listTools", name = "查询工具列表", description = "查询工具列表")
    @KLServiceResult(code = "result", name = "", description = "true", dataType = "LIST_TOOLS_RESULT")
    @Override
    public McpSchema.ListToolsResult listTools(
            @KLServiceParameter(code = "entityCode", name = "entityCode", dataType = "STRING", extraInfos = {"isRequired: true"}) String entityCode,
            @KLServiceParameter(code = "userId", name = "userId", dataType = "STRING") String userId
    ) {
        AtomicReference<String> result = new AtomicReference<>();

        String toolsListReqBody = """
                    {
                        "jsonrpc": "2.0",
                        "method": "tools/list",
                        "id": "96d57e63-2",
                        "params": {}
                    }
                """;
        getMcpResult(result, toolsListReqBody);

        // 发送获取工具http 请求，监听sse通道，将该结果组织成结果返回
        try {
            Map<String, Object> value = objectMapper.readValue(result.get(), new TypeReference<>() {
            });

            Map<String, Object> resultMap = (Map<String, Object>) value.get("result");

            McpSchema.ListToolsResult superListToolsResult = super.listTools(entityCode, userId);
            McpSchema.ListToolsResult thisToolsResult = objectMapper.convertValue(resultMap, McpSchema.ListToolsResult.class);
            if (null != superListToolsResult) {
                thisToolsResult.tools().addAll(superListToolsResult.tools());
            }

            return thisToolsResult;
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    @KLServiceDefinition(code = "executeTool", name = "查询工具列表", description = "查询工具列表")
    @KLServiceResult(code = "result", name = "", description = "true", dataType = "CALL_TOOL_RESULT")
    @Override
    public McpSchema.CallToolResult executeTool(
            @KLServiceParameter(code = "toolCode", name = "toolCode", dataType = "STRING", extraInfos = {"isRequired: true"}) String toolCode,
            @KLServiceParameter(code = "params", name = "params", dataType = "MAP") Map<String, Object> params
    ) {
        McpSchema.ListToolsResult superListToolsResult = super.listTools(ThreadLocalUtil.getEntityCode(), null);
        if (null != superListToolsResult) {
            boolean superMatch = superListToolsResult.tools().stream().anyMatch(tool -> tool.name().equalsIgnoreCase(toolCode));
            if (superMatch) {
                return super.executeTool(toolCode, params);
            }
        }

        McpSchema.ListToolsResult thisListToolsResult = this.listTools(ThreadLocalUtil.getEntityCode(), null);
        boolean thisMatch = thisListToolsResult.tools().stream().anyMatch(tool -> tool.name().equalsIgnoreCase(toolCode));
        if (!thisMatch) {
            log.error("当前实体未配置该MCP Server {}", toolCode);
            return McpSchema.CallToolResult.builder().content(new ArrayList<>()).isError(true).build();
        }

        AtomicReference<String> result = new AtomicReference<>();
        Map<String, Object> paramsMap = new HashMap<>();
        paramsMap.put("name", toolCode);
        paramsMap.put("arguments", params);

        McpSchema.JSONRPCRequest jsonrpcRequest = new McpSchema.JSONRPCRequest("2.0", "tools/call", "5df1368d-2", paramsMap);

        try {
            getMcpResult(result, objectMapper.writeValueAsString(jsonrpcRequest));
            String resultStr = result.get();
            if (resultStr.contains("error")) {
                return McpSchema.CallToolResult.builder().content(new ArrayList<>()).isError(true).build();
            }
            Map<String, Object> resultMap = objectMapper.readValue(resultStr, new TypeReference<>() {
            });

            return objectMapper.convertValue(resultMap.get("result"), McpSchema.CallToolResult.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    private Flux<String> getServerSentEvents(String url) {
        return WebClient.create().get()
                .uri(url)
                .retrieve()
                .bodyToFlux(String.class);
    }

    private void getMcpResult(AtomicReference<String> result, String request) {
        OkHttpClient okHttpClient = SpringContextUtil.getBean(OkHttpClient.class);
        AtomicReference<String> messageUrlSuffix = new AtomicReference<>();
        AtomicInteger count = new AtomicInteger(0);

        // 标准流程
        // 发送sse链接请求
        String baseUrl = "https://mcp.amap.com";
        String customUrl = "/sse?key=8b76c70c33ddb1196a486b5919589c36";

        getServerSentEvents(baseUrl + customUrl).doOnError(throwable -> {
            log.error("发送SSE链接失败", throwable);
            result.set("error");
        }).timeout(Duration.ofSeconds(30)).subscribe(message -> {
            int current = count.incrementAndGet();
            // 收到第一个返回，返回值是否为字符串
            if (1 == current) {
                messageUrlSuffix.set(message);
                try (Response initializeResponse = okHttpClient.newCall(createReq(baseUrl + message, initializeReqBody)).execute()) {
                    if (!initializeResponse.isSuccessful()) {
                        log.error("往外部MCP Server发送初始化请求失败{},", initializeResponse);
                        result.set("error");
                        return;
                        // todo
                    }
                } catch (Exception e) {
                    log.error("往外部MCP Server发送初始化请求失败,", e);
                    result.set("error");
                    return;
                }
            }

            if (2 == current) {
                // 如果请求成功，发送消息通知 http请求
                try (Response notificationResponse = okHttpClient.newCall(createReq(baseUrl + messageUrlSuffix.get(), notificationsReqBody)).execute()) {
                    if (!notificationResponse.isSuccessful()) {
                        log.error("往外部MCP Server发送消息通知请求失败{},", notificationResponse);
                        result.set("error");
                        return;
                    }

                    try (Response toolsListResponse = okHttpClient.newCall(createReq(baseUrl + messageUrlSuffix.get(), request)).execute()) {
                        if (!toolsListResponse.isSuccessful()) {
                            log.error("往外部MCP Server发送请求失败{},", toolsListResponse);
                            result.set("error");
                            return;
                        }
                    } catch (Exception e) {
                        log.error("往外部MCP Server发送请求失败,", e);
                        result.set("error");
                        return;
                    }
                } catch (Exception e) {
                    log.error("往外部MCP Server发送消息通知请求失败,", e);
                    result.set("error");
                    return;
                }
            }

            if (3 == current) {
                result.set(message);
                log.info("返回结果：{}", message);
            }
        });

        while (count.get() < 3 && result.get() == null) {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                log.error("线程休眠失败", e);
            }
        }
    }

    private Request createReq(String url, String requestBody) {
        MediaType mediaType = MediaType.parse("application/json");
        RequestBody body = RequestBody.create(requestBody, mediaType);
        log.info("createLlmRequest requestBody={}", requestBody);
        return new Request.Builder()
                .url(url)
                .post(body)
                .addHeader("Content-Type", "application/json")
                .build();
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
            if (!AgentState.IDLE.equals(getAgentState())) {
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

            // 获取缓存中的记忆
            Memory memory = memoryMap.computeIfAbsent(userId, k -> new Memory());
            List<QASingle> finalMemoryList = memory.getQASingles(sessionId, tsdbPersistence);
            QASingle qaSingle = new QASingle();
            qaSingle.addMessage(new Message().setContent(task).setRole("user"));
            eventSink.tryEmitNext("开始处理您的任务...\\n");
            final LocalStoreInfo localStoreInfo = ThreadLocalUtil.getLocalStoreInfo();

            executorService.execute(() -> {
                this.sessioThreadMap.put(sessionId, String.valueOf(Thread.currentThread().getId()));
                try {
                    ThreadLocalUtil.setLocalStoreInfo(localStoreInfo);
                    DataSet settingInfo = DataSet.fromJSON(new JSONObject(llmConfiguration.getSettingInfo()));
                    Object result = run(settingInfo, qaSingle);
                    if (result instanceof Boolean) {
                        log.info("任务已取消 {}", task);
                    } else if (result != null) {
                        eventSink.tryEmitNext(result.toString().replace("\n", "\\n"));
                        eventSink.tryEmitComplete();
                    }
                } catch (Exception e) {
                    log.error("reAct出错", e);
                    interruptExecutionReturn(eventSink, "reAct出错\\n", sessionId);
                }

                setAgentState(AgentState.IDLE);

                try {
                    finalMemoryList.add(qaSingle);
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

    // 阻塞式执行任务
//    @KLServiceResult(code = "result", name = "任务执行结果", description = "任务执行结果", dataType = "SEND_TASK_RESPONSE")
//    @KLServiceDefinition(code = "receiveTaskRequest", name = "阻塞式执行任务", description = "阻塞式执行任务")
//    public SendTaskResponse receiveTaskRequest(
//            @KLServiceParameter(code = "taskRequest", name = "任务请求", description = "任务请求", dataType = "SEND_TASK_REQUEST") SendTaskRequest taskRequest){
//        return new SendTaskResponse();
//    }

    // 流式执行任务
//    @KLServiceResult(code = "result", name = "任务执行结果", description = "任务执行结果", dataType = "TASK_UPDATE_EVENT")
//    @KLServiceDefinition(code = "receiveTaskRequest", name = "流式执行任务", description = "流式执行任务")
//    public TaskUpdateEvent<?> receiveTaskStreamRequest(
//            @KLServiceParameter(code = "taskRequest", name = "任务请求", description = "任务请求", dataType = "SEND_TASK_REQUEST") SendTaskRequest taskRequest){
//        return new TaskStatusUpdateEvent();
//    }

    // 分发任务
//    @KLServiceResult(code = "result", name = "分发任务", description = "分发任务", dataType = "NOTHING")
//    @KLServiceDefinition(code = "taskRequest", name = "分发任务", description = "分发任务")
//    public Object dispatchTask(SendTaskRequest taskRequest) {
//        return null;
//    }

    // 发送请求
//    @KLServiceResult(code = "result", name = "发送请求", description = "发送请求", dataType = "NOTHING")
//    @KLServiceDefinition(code = "sendRequest", name = "发送请求", description = "发送请求")
//    public void sendRequest(){
//
//    }

    public void interruptExecutionReturn(Sinks.Many<String> sink, String msg, String sessionId) {
        setAgentState(AgentState.IDLE);
        String threadId = this.sessioThreadMap.remove(sessionId);
        if (null != threadId) {
            this.threadCancelMap.remove(threadId);
        }
        sink.tryEmitNext(msg);
        sink.tryEmitComplete();
        log.warn("任务处理中断结束，智能体置为空闲状态。");
    }

    // TODO
    public void addTask(String task, String userId, String sessionId, DataSet settingInfo,
                        List<Map<String, Object>> toolsList, Sinks.Many<String> eventSink, List<QASingle> finalMemoryList) {
        List<QASingle> requestMemoryList = new ArrayList<>();
        try {
//            react(task, settingInfo, requestMemoryList, toolsList, eventSink);
        } catch (Exception e) {
            log.error("reAct出错", e);
//            interruptExecutionReturn(eventSink, "reAct出错\\n");
            try {
                saveSession(task, userId, sessionId, finalMemoryList);
            } catch (Exception e1) {
                log.error("保存会话失败", e1);
            }
            throw e;
        }
        try {
            saveSession(task, userId, sessionId, finalMemoryList);
        } catch (Exception e) {
            log.error("保存会话失败", e);
        }

    }

    Object run(DataSet settingInfo, QASingle qaSingle) {
        setAgentState(AgentState.RUNNING);
        // 步骤提示词
        Message nextStepPrompt = createMessage("user", settingInfo, "nextStepPrompt");
        // 系统提示词
        Message systemMessage = createMessage("system", settingInfo, "systemPrompt");
        // VLLM数据源
        IBasicType<?, ?> vllmDatasource = settingInfo.getData().getRowValue("vllmDatasource");
        if (null == vllmDatasource) {
            log.error("实体[entityCode={}]配置表未配置数据源", ThreadLocalUtil.getEntityCode());
            throw StatusCodeException.error(StatusCode.E_NOT_FOUND, String.format("实体[entityCode=%s}]配置表未配置数据源", ThreadLocalUtil.getEntityCode()));
        }

        String llmCode = vllmDatasource.getStringValue();
        DigitalSystem<?> llmDigitalSystem = DigitalSystemManager.getInstance().getEntity(llmCode);
        if (llmDigitalSystem == null) {
            log.error("数据源实例[id={}]不存在", llmCode);
            throw StatusCodeException.error(StatusCode.E_NOT_FOUND, String.format("数据源实例[id=%s]不存在", llmCode));
        }

        List<Message> allMessages = new ArrayList<>();
        allMessages.add(systemMessage);
        allMessages.add(qaSingle.getLastMessage());
        allMessages.add(nextStepPrompt);
        DataSet dataSet;
        try {
            KVCollection params = new KVCollection();
            params.setStringValue("content", JSON.toJSONString(allMessages));

            if (this.threadCancelMap.getOrDefault(String.valueOf(Thread.currentThread().getId()), false)) {
                log.info("任务已取消");
                return true;
            }

            dataSet = (DataSet) llmDigitalSystem.executeService("chatNoStreamOrigin", params);

            if (this.threadCancelMap.getOrDefault(String.valueOf(Thread.currentThread().getId()), false)) {
                log.info("任务已取消");
                return true;
            }

            if (dataSet == null) {
                throw new IllegalStateException("大模型返回数据集为空");
            }
            if (null == dataSet.getFirstRow() || dataSet.getFirstRow().isEmpty()) {
                log.error("AIAgent思考出错，大模型返回数据为空\\n");
                throw StatusCodeException.error(StatusCode.E_INTERNAL_ERROR, "AIAgent思考出错，大模型返回数据为空");
            }
            Object value = dataSet.getFirstRow().getValue("result");
            if (value == null) {
                throw StatusCodeException.error(StatusCode.E_INTERNAL_ERROR, "大模型返回结果字段为空");
            }
            JSONObject llmResponseJSON = JSONUtilities.readJSON(value.toString());
            log.info("大模型返回数据{}", llmResponseJSON.toString());

            JSONObject choice = llmResponseJSON.optJSONArray("choices")
                    .optJSONObject(0);
            if (choice == null) { // 新增choice校验
                throw StatusCodeException.error(StatusCode.E_INTERNAL_ERROR, "大模型返回choice格式异常");
            }

            return choice.optJSONObject("message").optString("content");
        } catch (Exception e) {
            log.error("请求大模型错误", e);
            throw StatusCodeException.error(StatusCode.E_SERVICE_UNAVAILABLE, "请求大模型错误", e);
        }

    }

    protected Message createMessage(String role, DataSet settingInfo, String sign) {
        IBasicType<?, ?> prompt = settingInfo.getData().getRowValue(sign);
        return new Message().setRole(role).setContent(prompt != null ? prompt.getStringValue() : "");
    }

    /*@KLServiceDefinition(code = "receiveTask", name = "接收任务", description = "接收任务")
    @KLServiceResult(code = "result", name = "任务执行结果", description = "任务执行结果", dataType = "MONO")
    @Override
    public Mono<String> receiveTask(@KLServiceParameter(code = "task", name = "用户问题", description = "用户问题", dataType = "STRING", extraInfos = {"isRequired:true"}) String task,
                                    @KLServiceParameter(code = "userId", name = "用户id", description = "用户id", dataType = "STRING", extraInfos = {"isRequired:true"}) String userId,
                                    @KLServiceParameter(code = "sessionId", name = "会话id", description = "会话id", dataType = "STRING", extraInfos = {"isRequired:true"}) String sessionId) {
        log.info("接收[task={}] [userId={}] [sessionId={}]", task, userId, sessionId);

        Mono<String> result = executeTaskBlock(task, userId, sessionId);

        log.info("执行结果[result={}]", result);
        return result;
    }

    @KLServiceDefinition(code = "receiveSubscribe", name = "接收订阅", description = "接收订阅")
    @KLServiceResult(code = "result", name = "任务执行结果", description = "任务执行结果", dataType = "STREAM")
    @Override
    public Flux<String> receiveSubscribe(@KLServiceParameter(code = "task", name = "用户问题", description = "用户问题", dataType = "STRING", extraInfos = {"isRequired:true"}) String task,
                                         @KLServiceParameter(code = "userId", name = "用户id", description = "用户id", dataType = "STRING", extraInfos = {"isRequired:true"}) String userId,
                                         @KLServiceParameter(code = "sessionId", name = "会话id", description = "会话id", dataType = "STRING", extraInfos = {"isRequired:true"}) String sessionId) {
        log.info("接收[task={}] [userId={}] [sessionId={}]", task, userId, sessionId);
        return executeTask(task, userId, sessionId);
    }*/

    /**
     * 发送订阅通知数据
     *
     * @param request
     * @param task
     * @param userId
     * @param sessionId
     */
    @Override
    public boolean sendPushNotification(PushNotificationConfig request, String task, String userId, String sessionId) {

        return true;
    }

    /**
     * 接收订阅通知数据
     *
     * @param taskId
     * @param task
     * @param userId
     * @param sessionId
     */
    @Override
    public void receivePushNotification(String taskId, String task, String userId, String sessionId) {

    }

    /**
     * 重新订阅任务
     *
     * @param task
     * @param userId
     * @param sessionId
     * @return
     */
    @Override
    public Flux<String> resubscribe(String task, String userId, String sessionId) {
        return null;
    }

    /**
     * 获取A2A信息
     *
     * @return
     */
    @Override
    public AgentCard getAgentCard() {
        return null;
    }

    /**
     * 获取任务状态
     *
     * @param taskId
     * @param historyLength
     * @return
     */
    @Override
    public Task getTask(String taskId, Integer historyLength) {
        log.info("Getting task {}", taskId);

        return null;
    }
}
