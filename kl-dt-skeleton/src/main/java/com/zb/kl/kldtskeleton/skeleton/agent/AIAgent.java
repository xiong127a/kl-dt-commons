package com.zb.kl.kldtskeleton.skeleton.agent;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.github.houbb.sensitive.word.bs.SensitiveWordBs;
import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntityConfig;
import com.zb.kl.kldtcommons.entity.LLMChat;
import com.zb.kl.kldtmetadata.metadata.annotations.*;
import com.zb.kl.kldtmetadata.types.CategoryType;
import com.zb.kl.kldtmetadata.types.ConfType;
import com.zb.kl.kldtppp.entity.dto.TSDBLlmSaveDto;
import com.zb.kl.kldtppp.tsdb.TSDBPersistence;
import com.zb.kl.kldtskeleton.aitools.utils.PlanningToolUtils;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystem;
import com.zb.kl.kldtskeleton.entity.AgentState;
import com.zb.kl.kldtskeleton.entity.LocalStoreInfo;
import com.zb.kl.kldtskeleton.entity.ReActEntity;
import com.zb.kl.kldtskeleton.llm.Message;
import com.zb.kl.kldtskeleton.llm.tool.Memory;
import com.zb.kl.kldtskeleton.llm.tool.QASingle;
import com.zb.kl.kldtskeleton.managers.DigitalSystemManager;
import com.zb.kl.kldtskeleton.mapper.LLMChatMapper;
import com.zb.kl.kldtskeleton.service.IA2AServiceProvider;
import com.zb.kl.kldtskeleton.service.IPlanAbleAgent;
import com.zb.kl.kldtskeleton.service.IReActAbleAgent;
import com.zb.kl.kldtskeleton.skeleton.DigitalTwin;
import com.zb.kl.kldtskeleton.utils.RunningOnlyTimeoutThreadPool;
import com.zb.kl.kldtskeleton.utils.SpringContextUtil;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import com.zb.kl.kldtskeleton.utils.ThreadPoolUtil;
import io.a2a.spec.PushNotificationConfig;
import io.a2a.spec.Task;
import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.transport.WebFluxSseClientTransport;
import io.modelcontextprotocol.spec.McpSchema;
import lombok.AccessLevel;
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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
        @KLConfigurationTable(code = "prompt", name = "提示词", description = "提示词", hidden = false, multiRow = false, order = -1010, type = ConfType.PROMPT, items = {
                @KLFieldDefinition(code = "systemPrompt", name = "系统提示词", dataType = "STRING", description = "系统提示词", ordinal = 1, extraInfos = {"isRequired:true"})
        }),
        @KLConfigurationTable(code = "datasource", name = "模型", description = "模型", hidden = false, multiRow = false, order = -1009, type = ConfType.LLM, items = {
                @KLFieldDefinition(code = "vllmDatasource", name = "VLLM数据源", dataType = "STRING", description = "VLLM数据源", ordinal = 1, extraInfos = {"confType:DATASOURCE_VLLM", "isRequired:true"}),
                @KLFieldDefinition(code = "temperature", name = "温度", dataType = "STRING", description = "核采样阈值。用于决定结果随机性取值越高随机性越强即相同的问题得到的不同答案的可能性越高。", ordinal = 2, extraInfos = {"isRequired:true"}),
                @KLFieldDefinition(code = "topp", name = "Top P", dataType = "STRING", description = "生成过程中核采样方法概率阈值。取值越大，生成的随机性越高;取值越小，生成的确定性越高。", ordinal = 3, extraInfos = {"isRequired:true"})
        }),
        @KLConfigurationTable(code = "mcp", name = "MCP服务配置", description = "MCP服务配置", hidden = false, multiRow = true, order = -1002, type = ConfType.MCP, items = {
                @KLFieldDefinition(code = "code", name = "编码", dataType = "STRING", description = "MCP服务编码", ordinal = 1, extraInfos = {"isRequired:true"}),
                @KLFieldDefinition(code = "url", name = "路径配置", dataType = "STRING", description = "MCP服务路径配置", ordinal = 2, extraInfos = {"isRequired:true"}),
                @KLFieldDefinition(code = "name", name = "名称", dataType = "STRING", description = "MCP服务名称", ordinal = 3, extraInfos = {"isRequired:true"}),
                @KLFieldDefinition(code = "description", name = "描述", dataType = "STRING", description = "MCP服务描述", ordinal = 4, extraInfos = {"isRequired:false"})
        }),
        @KLConfigurationTable(code = "knowledgeBase", name = "知识库", description = "知识库", hidden = false, multiRow = false, order = -1007, type = ConfType.KNOWLEDGE_BASE, items = {
                @KLFieldDefinition(code = "knowledgeBaseArray", name = "知识库集合", dataType = "STRING", description = "知识库集合", ordinal = 1, extraInfos = {"confType:KNOWLEDGE_BASE_ARRAY", "isRequired:false"}),
                @KLFieldDefinition(code = "knowledgeBaseConfig", name = "高级配置", dataType = "JSON", description = "高级配置", ordinal = 1, extraInfos = {"confType:CONFIG", "isRequired:false"})
        }),
        @KLConfigurationTable(code = "shortTermMemory", name = "短期记忆", description = "短期记忆", hidden = false, multiRow = false, order = -1006, type = ConfType.MEMORY_SHORT, items = {
                @KLFieldDefinition(code = "switch", name = "启用开关", dataType = "BOOLEAN", description = "启用开关", ordinal = 1, extraInfos = {"confType:SWITCH", "isRequired:true"}),
                @KLFieldDefinition(code = "maxTokenNum", name = "最大输出Token数", dataType = "INT", description = "最大输出Token数", ordinal = 2, extraInfos = {"isRequired:true", "defaultValue:4096"}),
                @KLFieldDefinition(code = "contextRoundsNum", name = "携带上下文轮数", dataType = "INT", description = "携带上下文轮数", ordinal = 3, extraInfos = {"isRequired:true", "defaultValue:5"})
        }),
        @KLConfigurationTable(code = "longTermMemory", name = "长期记忆", description = "长期记忆", hidden = false, multiRow = false, order = -1005, type = ConfType.MEMORY_LONG, items = {
                @KLFieldDefinition(code = "switch", name = "启用开关", dataType = "BOOLEAN", description = "启用开关", ordinal = 1, extraInfos = {"confType:SWITCH", "isRequired:true"})
        }),
        @KLConfigurationTable(code = "contentReview", name = "内容审查", description = "内容审查", hidden = false, multiRow = false, order = -1003, type = ConfType.REVIEW, items = {
                @KLFieldDefinition(code = "contentReviewArray", name = "内容审查集合", dataType = "STRING", description = "内容审查集合", ordinal = 1, extraInfos = {"confType:REVIEW_ARRAY", "isRequired:true"})
        })
})
@KLDigitalTwin(code = "AIAgent", name = "智能体", description = "智能体")
public class AIAgent extends DigitalTwin implements IA2AServiceProvider, IReActAbleAgent, IPlanAbleAgent {
    // key: userId value: 对话记忆
    protected Map<String, Memory> memoryMap = new ConcurrentHashMap<>();

    // key: sessionId value: 状态
    protected final Map<String, AgentState> agentStateMap = new ConcurrentHashMap<>();
    // 会话id -> 线程id
    protected final Map<String, String> sessionThreadMap = new ConcurrentHashMap<>();
    // 线程id -> 任务取消状态
    protected final Map<String, Boolean> threadCancelMap = new ConcurrentHashMap<>();

    // 会话
    private static final LLMChatMapper llmChatMapper = SpringContextUtil.getBean(LLMChatMapper.class);
    // openTSDB
    protected static final TSDBPersistence tsdbPersistence = SpringContextUtil.getBean(TSDBPersistence.class);
    protected final ThreadPoolExecutor executorService = ThreadPoolUtil.createThreadPool("agent");

    static final String NAME = "AIAgent";
    private static final String STEP_FORMAT = "执行步骤 %d/%d\\n";
    static final String DESCRIPTION = """
            AIAgent
               """;

    public void setSessionState(String sessionId, AgentState agentState) {
        agentStateMap.put(sessionId, agentState);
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

        String treadId = this.sessionThreadMap.get(sessionId);
        if (null != treadId) {
            this.threadCancelMap.put(treadId, true);
        }
        agentStateMap.put(sessionId, AgentState.IDLE);
        return true;
    }

    @KLServiceDefinition(code = "executeTaskBlock", name = "阻塞回复用户提问", description = "阻塞回复用户提问", category = CategoryType.AGENT)
    @KLServiceResult(code = "result", name = "任务执行结果", description = "任务执行结果", dataType = "MONO")
    public Mono<String> executeTaskBlock(
            @KLServiceParameter(code = "task", name = "用户问题", description = "用户问题", dataType = "STRING", extraInfos = {"isRequired:true"}) String task,
            @KLServiceParameter(code = "userId", name = "用户id", description = "用户id", dataType = "STRING", extraInfos = {"isRequired:true"}) String userId,
            @KLServiceParameter(code = "sessionId", name = "会话id", description = "会话id", dataType = "STRING", extraInfos = {"isRequired:true"}) String sessionId,
            @KLServiceParameter(code = "satoken", name = "satoken", description = "satoken", dataType = "STRING", extraInfos = {"isRequired:false"}) String satoken,
            @KLServiceParameter(code = "withPlan", name = "是否使用规划功能", description = "是否使用规划功能：是-true，否-false", dataType = "BOOLEAN", extraInfos = {"isRequired:false"}) Boolean withPlan,
            @KLServiceParameter(code = "historicalQuantity", name = "请求大模型时，携带的会话历史记录数量", description = "请求大模型时，携带的会话历史记录数量（每次prompt提问属于一次历史记录）",
                    dataType = "INT", extraInfos = {"isRequired:false"}) Integer historicalQuantity,
            @KLServiceParameter(code = "agentEntityCode", name = "agentEntityCode", description = "智能体编码", dataType = "STRING", extraInfos = {"isRequired:false"}) String agentEntityCode) {
        try {
            log.info("执行任务:{}", task);

            AgentState agentState = agentStateMap.get(sessionId);
            if (agentState != null && !AgentState.IDLE.equals(agentState)) {
                log.error("AiAgent状态非空闲，请稍后再试");
                return Mono.just("AiAgent状态非空闲，请稍后再试");
            }

            LocalStoreInfo storeInfo = ThreadLocalUtil.getLocalStoreInfo();
            if (storeInfo == null) {
                log.error("引擎模块运行时数据不完整");
                return Mono.just("引擎模块运行时数据不完整");
            }

            DigitalTwinEntityConfig configuration = entityConfigMapper.getByEntityCode(storeInfo.getEntityCode());
            if (configuration == null || StringUtils.isBlank(configuration.getConfigInfo())) {
                log.error("当前智能体的配置为空，请编辑保存该智能体的配置信息。");
                return Mono.just("当前智能体的配置为空，请编辑保存该智能体的配置信息。");
            }

            try {
                JSONObject settingInfo = new JSONObject(configuration.getConfigInfo());
                setSessionThreadMap(sessionId);

                reAct(ReActEntity.builder()
                        .task(task)
                        .userId(userId)
                        .sessionId(sessionId)
                        .settingInfo(settingInfo)
                        .withPlan(false)
                        .historicalQuantity(historicalQuantity).build());

                Object result = ThreadLocalUtil.getExtraInfo("result");

                log.info("任务执行结束[result={}]", result);
                return Mono.just(result != null ? result.toString() : "执行出错");
            } catch (Exception e) {
                log.error("reAct出错", e);
                return Mono.just("reAct出错");
            } finally {
                removeSessionThreadMap(sessionId);
            }
        } catch (Exception e) {
            log.error("执行任务出错", e);
            return Mono.just("执行任务出错，具体信息请查看后台日志。");
        }
    }

    protected void saveLlmChatMapper(String task, String userId, String sessionId, QASingle qaSingle) {
        // 会话列表
        LLMChat llmChat = llmChatMapper.getLLMChatByUserAndSessionId(userId, sessionId);
        if (llmChat == null) {
            llmChat = new LLMChat();
            DateTime dateTime = DateUtil.date();
            llmChat.setId(idWorker.nextId() + "").setUserId(userId).setSessionId(sessionId)
                    .setChatName(task.substring(0, Math.min(task.length(), 50)))
                    .setChatContent(qaSingle.generateSummary())
                    .setEntityCode(ThreadLocalUtil.getEntityCode())
                    .setCreateTime(dateTime).setUpdateTime(dateTime);
            llmChatMapper.insert(llmChat);
            log.warn("记录会话列表{}", JSON.toJSONString(llmChat));
        }
    }

    protected void saveLlmChatTsdb(String sessionId, QASingle qaSingle) {
        try {
            // openTSDB 存储
            TSDBLlmSaveDto t = new TSDBLlmSaveDto();
            // 将用户提问保存至记忆（user）
            t.setSessionId("llmChatHistory_refactor_" + sessionId.trim());
            t.setAbilityCode(ThreadLocalUtil.getAbilityCode());

            String content = DigitalTwin.objectMapper.writeValueAsString(qaSingle);
            t.setContent(content);
            tsdbPersistence.saveLlmChatHistory(t);
            log.warn("记录会话内容{}", content);
        } catch (Exception e) {
            log.error("记录会话内容失败", e);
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
                    String s = DigitalTwin.objectMapper.writeValueAsString(tool.inputSchema());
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
            thirdObj.put("type", "mcp");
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

    protected void wordForWord(String word, Sinks.Many<String> eventSink) {
        word.codePoints()            // IntStream
                .mapToObj(cp -> new String(Character.toChars(cp)))
                .forEach(eventSink::tryEmitNext);
    }

    @KLServiceDefinition(code = "executeTask", name = "流式回复用户提问", description = "流式回复用户提问", category = CategoryType.AGENT)
    @KLServiceResult(code = "result", name = "任务执行结果", description = "任务执行结果", dataType = "STREAM")
    public Flux<String> executeTask(
            @KLServiceParameter(code = "task", name = "用户问题", description = "用户问题", dataType = "STRING", extraInfos = {"isRequired:true"}) String task,
            @KLServiceParameter(code = "userId", name = "用户id", description = "用户id", dataType = "STRING", extraInfos = {"isRequired:true"}) String userId,
            @KLServiceParameter(code = "sessionId", name = "会话id", description = "会话id", dataType = "STRING", extraInfos = {"isRequired:true"}) String sessionId,
            @KLServiceParameter(code = "satoken", name = "satoken", description = "satoken", dataType = "STRING", extraInfos = {"isRequired:false"}) String satoken,
            @KLServiceParameter(code = "withPlan", name = "是否使用规划功能", description = "是否使用规划功能：是-true，否-false",
                    dataType = "BOOLEAN", extraInfos = {"isRequired:false"}) Boolean withPlan,
            @KLServiceParameter(code = "historicalQuantity", name = "请求大模型时，携带的会话历史记录数量", description = "请求大模型时，携带的会话历史记录数量（每次prompt提问属于一次历史记录）",
                    dataType = "INT", extraInfos = {"isRequired:false"}) Integer historicalQuantity,
            @KLServiceParameter(code = "agentEntityCode", name = "agentEntityCode", description = "智能体编码", dataType = "STRING", extraInfos = {"isRequired:false"}) String agentEntityCode) {
        log.info("执行任务:task={} userId={} sessionId={} withPlan={}", task, userId, sessionId, withPlan);

        // 创建一个 Sink，用于发布实时数据流
        Sinks.Many<String> eventSink = Sinks.many().multicast().onBackpressureBuffer();
        try {
//            wordForWord("开始处理您的任务...\\n", eventSink);
            eventSink.tryEmitNext("开始处理您的任务...\\n");
            AgentState agentState = agentStateMap.get(sessionId);
            if (null != agentState && !AgentState.IDLE.equals(agentState)) {
                eventSink.tryEmitNext("智能体状态非空闲，请稍后再试\\n");
                eventSink.tryEmitComplete();
                return eventSink.asFlux();
            }

            final LocalStoreInfo localStoreInfo = ThreadLocalUtil.getLocalStoreInfo();
            if (localStoreInfo == null) {
                return interruptExecutionReturn(sessionId, eventSink, "引擎模块运行时数据不完整\\n");
            }
            DigitalTwinEntityConfig configuration = entityConfigMapper.getByEntityCode(localStoreInfo.getEntityCode());
            if (configuration == null || StringUtils.isBlank(configuration.getConfigInfo())) {
                return interruptExecutionReturn(sessionId, eventSink, "当前智能体的配置为空，请编辑保存该智能体的配置信息。\\n");
            }
            JSONObject settingInfo = new JSONObject(configuration.getConfigInfo());
            JSONArray datasource;
            // VLLM数据源
            if (!settingInfo.has("datasource") || (datasource = settingInfo.getJSONArray("datasource")).isEmpty()) {
                return interruptExecutionReturn(sessionId, eventSink, "请选择大模型并保存当前配置");
            }
            if (!datasource.getJSONObject(0).has("vllmDatasource")) {
                return interruptExecutionReturn(sessionId, eventSink, "请选择大模型并保存当前配置");
            }
            String llmCode = datasource.getJSONObject(0).getString("vllmDatasource");
            DigitalSystem<?, ?> llmDigitalSystem = DigitalSystemManager.getInstance().getEntity(llmCode);
            if (llmDigitalSystem == null) {
                return interruptExecutionReturn(sessionId, eventSink, String.format("数据源实例[id=%s]不存在，请检查数据源实例初始化逻辑", llmCode));
            }

            RunningOnlyTimeoutThreadPool.submit(() -> {
                try {
                    ThreadLocalUtil.setLocalStoreInfo(localStoreInfo);
                    setSessionThreadMap(sessionId);

                    if (Boolean.TRUE.equals(withPlan)) {
                        SpringContextUtil.getBean(PlanningToolUtils.class)
                                .execute(ReActEntity.builder().task(task)
                                        .settingInfo(settingInfo)
                                        .eventSink(eventSink)
                                        .userId(userId)
                                        .withPlan(true)
                                        .aiAgent(this)
                                        .sessionId(sessionId)
                                        .historicalQuantity(historicalQuantity)
                                        .agentEntityCode(agentEntityCode)
                                        .build());
                    } else {
                        reAct(ReActEntity.builder().task(task)
                                .settingInfo(settingInfo)
                                .eventSink(eventSink)
                                .userId(userId)
                                .withPlan(false)
                                .sessionId(sessionId)
                                .historicalQuantity(historicalQuantity)
                                .agentEntityCode(agentEntityCode)
                                .build());
                    }
                } finally {
                    clear(sessionId);
                }
            });

            return eventSink.asFlux();
        } catch (Exception e) {
            log.error("初始化配置失败", e);
            eventSink.tryEmitNext(String.format("初始化配置失败[%s]", e.getMessage()));
            eventSink.tryEmitComplete();
            return eventSink.asFlux();
        }
    }

    public void clear(String sessionId) {
        removeSessionThreadMap(sessionId);
        ThreadLocalUtil.clear();
    }

    /**
     * 绑定会话与线程关系
     *
     * @param sessionId
     */
    public void setSessionThreadMap(String sessionId) {
        sessionThreadMap.put(sessionId, String.valueOf(Thread.currentThread().getId()));
    }

    /**
     * 移除会话与线程关系
     *
     * @param sessionId
     */
    protected void removeSessionThreadMap(String sessionId) {
        String threadId = sessionThreadMap.remove(sessionId);
        if (null != threadId) {
            this.threadCancelMap.remove(threadId);
        }
    }

    public Flux<String> executeTaskWithPlan(String task, String userId, String sessionId, String satoken, String agentEntityCode) {
        return executeTask(task, userId, sessionId, satoken, true, null, agentEntityCode);
    }

    public boolean getCurrentThreadCancelState() {
        return threadCancelMap.getOrDefault(String.valueOf(Thread.currentThread().getId()), false);
    }

    public boolean getCurrentThreadCancelState(long threadId) {
        return threadCancelMap.getOrDefault(threadId + "", false);
    }

    public void reAct(ReActEntity reActEntity) {
        int currentStep = 0;
        int steps = 1;
        QASingle qaSingle = new QASingle();
        String userId = reActEntity.getUserId();
        Memory memory = memoryMap.computeIfAbsent(userId, k -> new Memory());
        Sinks.Many<String> eventSink = reActEntity.getEventSink();
        String sessionId = reActEntity.getSessionId();
        Boolean withPlan = reActEntity.getWithPlan();
        String task = reActEntity.getTask();
        try {
            List<QASingle> historyMemory = memory.getQASingles(sessionId, tsdbPersistence);
            agentStateMap.put(sessionId, AgentState.RUNNING);
            Message userPromptMessage = null;

            if (reActEntity.getSettingInfo().has("reAct")) {
                JSONObject reAct = reActEntity.getSettingInfo().getJSONArray("reAct").getJSONObject(0);
                if (reAct.has("userPrompt")) {
                    userPromptMessage = new Message().setRole("user").setContent(reAct.getString("userPrompt"));
                }
                if (reAct.has("maxSteps")) {
                    steps = reAct.getInt("maxSteps") + 1;
                }
            }

            while (currentStep < steps && !AgentState.FINISHED.equals(agentStateMap.get(sessionId)) && !getCurrentThreadCancelState()) {
                try {
                    if (currentStep == 0) {
                        // 将用户id信息带上
                        qaSingle.addMessage(new Message().setRole("user").setContent(task + "，用户id为" + userId));
                    }
                    if (null != eventSink && !withPlan && reActEntity.getAiAgent() instanceof ToolAgent) {
                        eventSink.tryEmitNext(String.format(STEP_FORMAT, currentStep + 1, steps));
                    }
                    step(reActEntity.setQaSingle(qaSingle)
                            .setHistoryMemory(historyMemory)
                            .setUserPromptMessage(userPromptMessage)
                            .setAiAgent(this));
                } catch (Exception e) {
                    log.error("reAct出错", e);
                    if (null != eventSink) {
                        eventSink.tryEmitNext(e.getMessage() + "\\n");
                    }
                    break;
                }

                Message message = updateNextStepMessage(qaSingle, userPromptMessage);
                if (message != null) {
                    userPromptMessage = message;
                }
                currentStep++;
            }
        } finally {
            handleCompletion(eventSink, currentStep, withPlan, steps, qaSingle, sessionId);
            saveLlmChatMapper(task, userId, sessionId, qaSingle);
            saveLlmChatTsdb(sessionId, qaSingle);
            memory.addQA(sessionId, qaSingle);
        }
    }

    public void buildAndReturn(QASingle qaSingle) {
        String content = qaSingle.getLastMessage().getContent();
        boolean contains = content.contains(THINK_END);
        String result;
        if (contains) {
            result = content.split(THINK_END)[1].replace("\n", "\\n");
            log.info("构建任务处理最后结果{}", result);
            ThreadLocalUtil.setExtraInfo("result", result);
        } else {
            // 调用终结工具时，没有返回结果，则取上一次工具执行结果作为最终结果
            log.info("构建任务处理最后结果{}", content);
            ThreadLocalUtil.setExtraInfo("result", content);
        }
    }

    private Message updateNextStepMessage(QASingle qa, Message nextStepMessage) {
        if (isStuck(qa) && null != nextStepMessage) {
            return new Message().setRole("user").setContent(STUCK_PROMPT + nextStepMessage.getContent());
        }
        return null;
    }

    private void handleCompletion(Sinks.Many<String> sink, int currentStep, boolean withPlan, int steps, QASingle qaSingle, String sessionId) {
        agentStateMap.put(sessionId, AgentState.IDLE);
        if (getCurrentThreadCancelState()) {
            if (null != sink && !withPlan) {
                sink.tryEmitNext("任务取消。\\n");
                sink.tryEmitComplete();
            }
            return;
        }
        Object result = ThreadLocalUtil.getExtraInfo("result");
        if (null != sink && null != result) {
            // 大模型建议终止，或者大模型返回数据中没有工具信息
            sink.tryEmitNext(result + "\\n");
        } else if (currentStep >= steps) {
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
            sink.tryEmitNext("任务处理结束。\\n");
            sink.tryEmitComplete();
        }
    }

    public Flux<String> interruptExecutionReturn(String sessionId, Sinks.Many<String> sink, String msg) {
        agentStateMap.put(sessionId, AgentState.IDLE);
        log.warn(msg);
        if (null != sink) {
            sink.tryEmitNext(msg);
            sink.tryEmitComplete();
            return sink.asFlux();
        }
        return null;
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
    public String agentCard() {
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

    /**
     * 初始化敏感词
     * @param sensitiveWords 敏感词
     */
    public static SensitiveWordBs initSensitive(List<String> sensitiveWords) {
        return SensitiveWordBs.newInstance()
                .wordDeny(() -> sensitiveWords) // 使用 Lambda 表达式提供敏感词列表
                .ignoreCase(true)    // 忽略大小写
                .ignoreWidth(true)   // 忽略全角半角
                .init(); // 初始化
    }

}
