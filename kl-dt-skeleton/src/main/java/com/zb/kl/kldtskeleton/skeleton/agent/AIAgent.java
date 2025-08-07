package com.zb.kl.kldtskeleton.skeleton.agent;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntityConfig;
import com.zb.kl.kldtcommons.entity.LLMChat;
import com.zb.kl.kldtmetadata.a2a.domain.entity.*;
import com.zb.kl.kldtmetadata.metadata.annotations.*;
import com.zb.kl.kldtmetadata.types.CategoryType;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.basictypes.BasicBoolean;
import com.zb.kl.kldtmetadata.types.basictypes.BasicString;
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
import com.zb.kl.kldtskeleton.service.IA2AServiceProvider;
import com.zb.kl.kldtskeleton.skeleton.DigitalTwin;
import com.zb.kl.kldtskeleton.utils.SpringContextUtil;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.transport.WebFluxSseClientTransport;
import io.modelcontextprotocol.spec.McpSchema;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;

import java.util.*;
import java.util.concurrent.*;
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
                @KLFieldDefinition(code = "systemPrompt", name = "系统提示词", dataType = "STRING", description = "系统提示词", ordinal = 1)
        }),
        @KLConfigurationTable(code = "datasource", name = "大模型", description = "大模型", hidden = false, multiRow = false, order = 1, items = {
                @KLFieldDefinition(code = "vllmDatasource", name = "VLLM数据源", dataType = "STRING", description = "VLLM数据源", ordinal = 1, extraInfos = {"confType:DATASOURCE_VLLM", "isRequired:true"})
        }),
        @KLConfigurationTable(code = "mcp", name = "MCP服务配置", description = "MCP服务配置", hidden = false, multiRow = true, order = 2, items = {
                @KLFieldDefinition(code = "code", name = "编码", dataType = "STRING", description = "MCP服务编码", ordinal = 1, extraInfos = {"isRequired:true"}),
                @KLFieldDefinition(code = "url", name = "路径配置", dataType = "STRING", description = "MCP服务路径配置", ordinal = 2, extraInfos = {"isRequired:true"}),
                @KLFieldDefinition(code = "name", name = "名称", dataType = "STRING", description = "MCP服务名称", ordinal = 3, extraInfos = {"isRequired:true"}),
                @KLFieldDefinition(code = "description", name = "描述", dataType = "STRING", description = "MCP服务描述", ordinal = 4, extraInfos = {"isRequired:false"})
        }),
})
@KLDigitalTwin(code = "AIAgent", name = "智能体", description = "智能体")
public class AIAgent extends DigitalTwin implements IA2AServiceProvider {
    String system_prompt;
    DigitalSystem<?,?> digitalSystem;
    // key: userId value: 对话记忆
    protected Map<String, Memory> memoryMap = new HashMap<>();
    @Setter
    @Getter
    AgentState agentState = AgentState.IDLE; // 默认IDLE
    // 会话id -> 线程id
    protected final Map<String, String> sessioThreadMap = new ConcurrentHashMap<>();
    // 线程id -> 任务取消状态
    protected final Map<String, Boolean> threadCancelMap = new ConcurrentHashMap<>();
    protected final ExecutorService executorService = Executors.newFixedThreadPool(10);
    // 会话
    private static final LLMChatMapper llmChatMapper = SpringContextUtil.getBean(LLMChatMapper.class);
    // openTSDB
    protected static final TSDBPersistence tsdbPersistence = SpringContextUtil.getBean(TSDBPersistence.class);

    static final String NAME = "AIAgent";
    static final String DESCRIPTION = """
            AIAgent
               """;

    // 初始化LLM和Memory
    void initializeAgent() {

    }

    void updateMemory(String role, String content, Map<String, Object> otherArgs) {
    }

    @KLServiceDefinition(code = "getMcpConfig", name = "获取mcp配置信息", description = "获取mcp配置信息", category = CategoryType.MCP)
    @KLServiceResult(code = "result", name = "mcp配置信息", description = "mcp配置信息", dataType = "JSON_ARRAY")
    public JSONArray getMcpConfig(@KLServiceParameter(code = "entityCode", name = "实体编码", description = "实体编码", dataType = "STRING") String entityCode) {
        JSONArray result = new JSONArray();
        if (StringUtils.isEmpty(entityCode)) {
            log.error("实体code不能为空");
            throw StatusCodeException.error(StatusCode.E_INVALID_PARAM, "实体code不能为空");
        }

        DigitalTwinEntityConfig configuration = entityConfigMapper.getByEntityCode(entityCode);
        if (null == configuration) {
            log.warn("实体[{}]配置为空", entityCode);
            return result;
        }

        JSONObject jsonObject = new JSONObject(configuration.getConfigInfo());
        if (!jsonObject.has("mcp")) {
            return result;
        }

        JSONArray mcp = jsonObject.getJSONArray("mcp");
        if (mcp.isEmpty()) {
            return null;
        }

        return mcp;
    }

    @KLServiceDefinition(code = "cancelTask", name = "取消任务", description = "取消任务", category = CategoryType.AGENT)
    @KLServiceResult(code = "result", name = "任务执行结果", description = "任务执行结果", dataType = "BOOLEAN")
    @Override
    public boolean cancelTask(
            @KLServiceParameter(code = "taskId", name = "任务id", description = "任务id", dataType = "STRING", extraInfos = {"isRequired:false"}) String taskId,
            @KLServiceParameter(code = "sessionId", name = "会话id", description = "会话id", dataType = "STRING", extraInfos = {"isRequired:true"}) String sessionId) {
        log.info("取消任务:{} {}", taskId, sessionId);

        String treadId = this.sessioThreadMap.get(sessionId);
        if (null != treadId) {
            this.threadCancelMap.put(treadId, true);
        }
        setAgentState(AgentState.IDLE);
        return true;
    }

    @KLServiceDefinition(code = "executeTaskBlock", name = "阻塞回复用户提问", description = "阻塞回复用户提问", category = CategoryType.AGENT)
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

        DigitalTwinEntityConfig llmConfiguration = entityConfigMapper.getByEntityCode(storeInfo.getEntityCode());
        if (llmConfiguration == null || StringUtils.isBlank(llmConfiguration.getConfigInfo())) {
            log.error("实体[entityCode={}]配置表信息为空，请检查程序", ThreadLocalUtil.getEntityCode());
            return Mono.just(String.format("实体[entityCode=%s]配置表信息为空，请检查程序", ThreadLocalUtil.getEntityCode()));
        }

        // 获取缓存中的记忆
        Memory memory = memoryMap.computeIfAbsent(userId, k -> new Memory());
        List<QASingle> finalMemoryList = memory.getQASingles(sessionId, tsdbPersistence);
        QASingle qaSingle = new QASingle();
        qaSingle.addMessage(new Message().setContent(task).setRole("user"));
        try {
            JSONObject settingInfo = new JSONObject(llmConfiguration.getConfigInfo());

            this.sessioThreadMap.put(sessionId, String.valueOf(Thread.currentThread().getId()));
            Object result = run(settingInfo, qaSingle, null);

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
            interruptExecutionReturn(null, "reAct出错\\n", sessionId);
            return Mono.just("任务执行失败");
        }
    }

    protected void saveSession(String task, String userId, String sessionId, List<QASingle> finalMemoryList) {
        try {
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
        } catch (Exception e) {
            log.error("保存会话失败,e={}", e);
        }
    }

    public JSONArray listAllTools(
            @KLServiceParameter(code = "entityCode", name = "entityCode", dataType = "STRING", extraInfos = {"isRequired: true"}) String entityCode,
            @KLServiceParameter(code = "otherMcpArr", name = "otherMcpArr", dataType = "JSON_ARRAY", extraInfos = {"isRequired: false"}) List<JSONObject> otherMcpArr
    ) {
        JSONArray resultArr = super.listAllTools(entityCode, null);
        Map<String, List<McpSchema.Tool>> toolsMap = this.thirdPartyTools(entityCode, otherMcpArr);
        for (String key : toolsMap.keySet()) {
            List<McpSchema.Tool> tools = toolsMap.get(key);
            List<JSONObject> toolList = tools.stream().map(tool -> {
                JSONObject obj = new JSONObject();
                obj.put("code", tool.name());
                obj.put("name", tool.name());
                try {
                    String s = objectMapper.writeValueAsString(tool.inputSchema());
                    obj.put("inputSchema", new JSONObject(s));
                } catch (JsonProcessingException e) {
                    throw new RuntimeException(e);
                }
                obj.put("description", tool.description());
                return obj;
            }).toList();
            JSONObject thirdObj = new JSONObject();
            thirdObj.put("code", key);
            thirdObj.put("tools", toolList);
            thirdObj.put("description", "");
            resultArr.put(thirdObj);
        }
        return resultArr;
    }

    @Override
    public McpSchema.ListToolsResult listTools(
            @KLServiceParameter(code = "entityCode", name = "entityCode", dataType = "STRING", extraInfos = {"isRequired: true"}) String entityCode,
            @KLServiceParameter(code = "userId", name = "userId", dataType = "STRING") String userId
    ) {
        McpSchema.ListToolsResult listToolsResult = super.listTools(entityCode, userId);
        Map<String, List<McpSchema.Tool>> toolsMap = thirdPartyTools(entityCode, null);
        if (!toolsMap.isEmpty()) {
            toolsMap.values().forEach(list -> listToolsResult.tools().addAll(list));
        }
        return listToolsResult;
    }

    private Map<String, List<McpSchema.Tool>> thirdPartyTools(String entityCode, List<JSONObject> otherMcpArr) {
        Map<String, List<McpSchema.Tool>> toolsMap = new HashMap<>();
        JSONArray mcps = getMcpConfig(entityCode);
        if (mcps == null) {
            return toolsMap;
        }
        if (otherMcpArr != null && !otherMcpArr.isEmpty()) {
            mcps.putAll(otherMcpArr);
        }
        if (mcps.isEmpty()) {
            return toolsMap;
        }

        CountDownLatch count = new CountDownLatch(mcps.length());
        ExecutorService fixedThreadPool = Executors.newFixedThreadPool(mcps.length());
        for (Object mcp : mcps) {
            fixedThreadPool.execute(() -> {
                JSONObject jsonObject = (JSONObject) mcp;
                String code = jsonObject.getString("code");
                var transport = new WebFluxSseClientTransport(WebClient.builder().baseUrl(jsonObject.getString("url")));
                try (var client = McpClient.sync(transport).build()) {
                    client.initialize();

                    // List and demonstrate tools
                    client.ping();

                    McpSchema.ListToolsResult toolsList = client.listTools();
                    List<McpSchema.Tool> tools = new ArrayList<>();
                    toolsList.tools().forEach(tool -> {
                        tools.add(new McpSchema.Tool(code + "#" + tool.name(), tool.description(), tool.inputSchema()));
                    });
                    toolsMap.put(code, tools);
                    client.closeGracefully();
                } catch (Exception e) {
                    log.error("Error", e);
                } finally {
                    count.countDown();
                }
            });
        }

        try {
            fixedThreadPool.shutdown();
            boolean ignore = count.await(6, TimeUnit.SECONDS);

            return toolsMap; // Return the future
        } catch (InterruptedException e) {
            log.error("Error", e);
            return toolsMap;
        }
    }

    @Override
    public McpSchema.CallToolResult executeTool(
            @KLServiceParameter(code = "entityCode", name = "entityCode", dataType = "STRING", extraInfos = {"isRequired: true"}) String entityCode,
            @KLServiceParameter(code = "toolCode", name = "toolCode", dataType = "STRING", extraInfos = {"isRequired: true"}) String toolCode,
            @KLServiceParameter(code = "params", name = "params", dataType = "MAP") Map<String, Object> params
    ) throws Exception {
        // 若是js服务，则直接调用
        McpSchema.ListToolsResult superListToolsResult = super.listTools(ThreadLocalUtil.getEntityCode(), null);
        if (null != superListToolsResult) {
            boolean superMatch = superListToolsResult.tools().stream().anyMatch(tool -> tool.name().equalsIgnoreCase(toolCode));
            if (superMatch) {
                return super.executeTool(entityCode, toolCode, params);
            }
        }

        AtomicReference<McpSchema.CallToolResult> result = new AtomicReference<>();
        JSONArray mcps = getMcpConfig(entityCode);
        if (null == mcps) {
            return new McpSchema.CallToolResult("该实体未配置mcp服务", true);
        }

        // gaode#maps_service
        if (!toolCode.contains("#")) {
            return new McpSchema.CallToolResult("该实体未配置mcp服务", true);
        }
        String[] split = toolCode.split("#");
        String mcpCode = split[0];
        String detailToolCode = split[1];
        JSONObject mcpJsonObject = null;
        for (Object mcp : mcps) {
            JSONObject jsonObject = (JSONObject) mcp;
            if (mcpCode.equals(jsonObject.getString("code"))) {
                mcpJsonObject = jsonObject;
                break;
            }
        }
        if (null == mcpJsonObject) {
            return new McpSchema.CallToolResult("未找到对应的mcp服务", true);
        }

        JSONObject finalMcpJsonObject = mcpJsonObject;
        CountDownLatch count = new CountDownLatch(1);
        ExecutorService fixedThreadPool = Executors.newFixedThreadPool(1);
        fixedThreadPool.execute(() -> {
            var transport = new WebFluxSseClientTransport(WebClient.builder().baseUrl(finalMcpJsonObject.getString("url")));
            try (var client = McpClient.sync(transport).build()) {
                client.initialize();

                // List and demonstrate tools
                client.ping();

                McpSchema.ListToolsResult toolsList = client.listTools();
                if (toolsList.tools().stream().anyMatch(tool -> tool.name().equalsIgnoreCase(detailToolCode))) {
                    McpSchema.CallToolResult callToolResult = client.callTool(new McpSchema.CallToolRequest(detailToolCode,
                            params));

                    result.set(callToolResult);
                }
            } catch (Exception e) {
                log.error("Error", e);
            } finally {
                count.countDown();
            }
        });

        try {
            fixedThreadPool.shutdown();
            var ignore = count.await(15, TimeUnit.SECONDS);
            return result.get(); // Return the future
        } catch (InterruptedException e) {
            log.error("Error", e);
            return new McpSchema.CallToolResult("", true);
        }
    }

    @KLServiceDefinition(code = "executeTask", name = "流式回复用户提问", description = "流式回复用户提问", category = CategoryType.AGENT)
    @KLServiceResult(code = "result", name = "任务执行结果", description = "任务执行结果", dataType = "STREAM")
    public Flux<String> executeTask(
            @KLServiceParameter(code = "task", name = "用户问题", description = "用户问题", dataType = "STRING", extraInfos = {"isRequired:true"}) String task,
            @KLServiceParameter(code = "userId", name = "用户id", description = "用户id", dataType = "STRING", extraInfos = {"isRequired:true"}) String userId,
            @KLServiceParameter(code = "sessionId", name = "会话id", description = "会话id", dataType = "STRING", extraInfos = {"isRequired:true"}) String sessionId,
            @KLServiceParameter(code = "withPlan", name = "是否使用规划功能", description = "是否使用规划功能：是-true，否-false", dataType = "BOOLEAN", extraInfos = {"isRequired:false"}) Boolean withPlan
    ) {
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
                return interruptExecutionReturn(eventSink, "executeTask LocalStoreInfo is null\\n", sessionId);
            }
            DigitalTwinEntityConfig configuration = entityConfigMapper.getByEntityCode(storeInfo.getEntityCode());
            if (configuration == null || StringUtils.isBlank(configuration.getConfigInfo())) {
                return interruptExecutionReturn(eventSink, "executeTask llmConfiguration is null\\n", sessionId);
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
                    JSONObject settingInfo = new JSONObject(configuration.getConfigInfo());
                    Object result = run(settingInfo, qaSingle, eventSink);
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
            return interruptExecutionReturn(eventSink, "组装工具信息、记忆信息失败\\n", sessionId);
        }
    }

    public Flux<String> interruptExecutionReturn(Sinks.Many<String> sink, String msg, String sessionId) {
        setAgentState(AgentState.IDLE);
        String threadId = this.sessioThreadMap.remove(sessionId);
        if (null != threadId) {
            this.threadCancelMap.remove(threadId);
        }
        log.warn("任务处理中断结束，智能体置为空闲状态。");
        if (null != sink) {
            sink.tryEmitNext(msg);
            sink.tryEmitComplete();
            return sink.asFlux();
        }

        return null;
    }

    Object run(JSONObject settingInfo, QASingle qaSingle, Sinks.Many<String> eventSink) {
        setAgentState(AgentState.RUNNING);
        // VLLM数据源
        if (!settingInfo.has("datasource") || settingInfo.getJSONArray("datasource").isEmpty() ||
                !settingInfo.getJSONArray("datasource").getJSONObject(0).has("vllmDatasource") ||
                settingInfo.getJSONArray("datasource").getJSONObject(0).getString("vllmDatasource").isEmpty()) {
            if (null != eventSink) eventSink.tryEmitNext("请选择大模型并保存当前配置");
            throw StatusCodeException.error(StatusCode.E_NOT_FOUND, "请选择大模型并保存当前配置");
        }
        String llmCode = settingInfo.getJSONArray("datasource").getJSONObject(0).getString("vllmDatasource");
        DigitalSystem<?, ?> llmDigitalSystem = DigitalSystemManager.getInstance().getEntity(llmCode);
        if (llmDigitalSystem == null) {
            if ((null != eventSink))
                eventSink.tryEmitNext(String.format("数据源实例[id=%s]不存在，请检查数据源实例初始化逻辑", llmCode));
            throw StatusCodeException.error(StatusCode.E_NOT_FOUND, String.format("数据源实例[id=%s]不存在，请检查数据源实例初始化逻辑", llmCode));
        }
        List<Message> allMessages = new ArrayList<>();
        if (settingInfo.has("prompt") && settingInfo.getJSONArray("prompt").getJSONObject(0).has("systemPrompt")) {
            Message sysMessage = new Message().setRole("system").setContent(settingInfo.getJSONArray("prompt").getJSONObject(0).getString("systemPrompt"));
            allMessages.add(sysMessage);
        }
        allMessages.add(qaSingle.getLastMessage());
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
    @KLServiceDefinition(code = "agentCard", name = "获取智能体信息", description = "获取智能体信息", category = CategoryType.AGENT)
    @KLServiceResult(code = "result", name = "智能体描述信息", description = "智能体描述信息", dataType = "STRING")
    @Override
    public AgentCard agentCard() {
        AgentCapabilities capabilities = new AgentCapabilities();
        AgentSkill skill = AgentSkill.builder()
                .id(NAME)
                .name(NAME)
                .description(DESCRIPTION)
                .tags(List.of("操作回放", "将用户操作录制步骤回放"))
                .examples(Collections.singletonList("将文件a作为附件发送邮件"))
                .inputModes(Collections.singletonList("text"))
                .outputModes(Collections.singletonList("text"))
                .build();
        AgentCard agentCard = new AgentCard();
        agentCard.setName(NAME);
        agentCard.setDescription(DESCRIPTION);
        agentCard.setUrl("http://127.0.0.1:7667/kunlun/dt/api/entity/MagicAgent/Services/【方法名】");
        agentCard.setVersion("1.0.0");
        agentCard.setCapabilities(capabilities);
        agentCard.setSkills(Collections.singletonList(skill));
        return agentCard;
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

    private KVCollection buildResult(final boolean status, final String msg) {
        final KVCollection result = new KVCollection();
        result.put("status", new BasicBoolean(status));
        result.put("message", new BasicString(msg));
        return result;
    }

}
