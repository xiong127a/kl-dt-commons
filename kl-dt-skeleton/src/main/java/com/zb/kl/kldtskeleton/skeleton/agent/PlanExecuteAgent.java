package com.zb.kl.kldtskeleton.skeleton.agent;

import cn.hutool.core.bean.BeanUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.google.common.collect.Lists;
import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntityConfig;
import com.zb.kl.kldtcommons.entity.dto.aitools.PlanExecuteAgentResult;
import com.zb.kl.kldtmetadata.metadata.annotations.KLDigitalTwin;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceParameter;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceResult;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.basictypes.APIResponse;
import com.zb.kl.kldtmetadata.types.basictypes.BasicInteger;
import com.zb.kl.kldtmetadata.types.basictypes.BasicJSON;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtskeleton.entity.AgentState;
import com.zb.kl.kldtskeleton.entity.LocalStoreInfo;
import com.zb.kl.kldtskeleton.entity.PlanExecuteFunction;
import com.zb.kl.kldtskeleton.llm.Message;
import com.zb.kl.kldtskeleton.llm.tool.Function;
import com.zb.kl.kldtskeleton.llm.tool.QASingle;
import com.zb.kl.kldtskeleton.managers.DigitalTwinManager;
import com.zb.kl.kldtskeleton.service.ICallToolAbleAgent;
import com.zb.kl.kldtskeleton.skeleton.DigitalTwin;
import com.zb.kl.kldtskeleton.skeleton.agent.toolservice.IMagicAgentUserToolsService;
import com.zb.kl.kldtskeleton.skeleton.service.IMagicAgentTaskToolsService;
import com.zb.kl.kldtskeleton.utils.DigitalEntityReserver;
import com.zb.kl.kldtskeleton.utils.SpringContextUtil;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import lombok.AccessLevel;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @date 2025/6/14 11:52
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Slf4j
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
@KLDigitalTwin(code = "PlanExecuteAgent", name = "PlanExecuteAgent", description = "带规划能力及执行能力的智能体")
public class PlanExecuteAgent extends ToolAgent {
    /**
     * 叶子节点id：
     *      参数：值
     * {
     * 	    "sessionId" : {
     * 		    "103" : {
     * 			    "103#密码" : null,
     * 			    "103#收件人" : null
     *              }
     *         }
     * }
     */
    private final Map<String, Map<String, Map<String, Object>>> functionParameterMap = new ConcurrentHashMap<>();
    /**
     *  会话id：
     *      叶子节点id
     *      软件名称
     *      该叶子节点到最顶级节点的信息
     *  {
     * 	    "sessionId": {
     * 		        "102": {
     * 			        "softwareName": "谷歌浏览器",
     * 			        "operation": [
     * 				        "打开网址"
     * 			          ]},
     * 		          "103": {
     * 			        "softwareName": "方舟研发管理系统",
     * 			        "operation": [
     * 				        "登录",
     * 				        "迭代",
     * 				        "任务"]}}
     *  }
     */
    private final Map<String, Map<String, Map<String, Object>>> softwareNodeMap = new ConcurrentHashMap<>();
    /**
     * 叶子节点id：必要参数
     * {
     * 	"sessionId" : {
     * 		"103" : [
     * 			"103#密码",
     * 			"103#收件人",
     * 			"102#地址"
     * 		]}
     * }
     */
    private final Map<String, Map<String, List<String>>> nodeParameterMap = new ConcurrentHashMap<>();
    private final Map<String, Boolean> startExecuteStatusMap = new ConcurrentHashMap<>();
    private final Map<String, AtomicInteger> supplementParamsStatusMap = new ConcurrentHashMap<>();
    private static final IMagicAgentTaskToolsService magicAgentTaskToolsService = SpringContextUtil.getBean(IMagicAgentTaskToolsService.class);
    private static final IMagicAgentUserToolsService magicAgentUserToolsService = SpringContextUtil.getBean(IMagicAgentUserToolsService.class);
    private static final Pattern pattern = Pattern.compile("([^\\\\]+)\\\\");
    private static final int COUNT_DOWN = 5 * 60;

    boolean getExecuteStatus(String sessionId) {
        return startExecuteStatusMap.getOrDefault(sessionId, false);
    }

    void setStartExecute(String sessionId, boolean startExecute) {
        startExecuteStatusMap.put(sessionId, startExecute);
    }

    @KLServiceDefinition(code = "supplementParams", name = "补充必要参数", description = "补充必要参数")
    @KLServiceResult(code = "result", name = "补充必要参数", dataType = "NOTHING", description = "补充必要参数")
    public void supplementParams(@KLServiceParameter(code = "params", name = "参数", description = "参数", dataType = "STRING", extraInfos = {"isRequired:true"}) String params,
                                 @KLServiceParameter(code = "sessionId", name = "会话id", description = "会话id", dataType = "STRING", extraInfos = {"isRequired:true"}) String sessionId) {
        Map<String, Map<String, Object>> functionParamMap = functionParameterMap.get(sessionId);
        if (null == functionParamMap) {
            throw StatusCodeException.error(StatusCode.E_BAD_REQUEST, "当前会话id不存在执行任务。");
        }
        if (params.isEmpty()) {
            return;
        }
        params = params.replaceAll("；", ";").replaceAll("：", ":");
        String[] split;
        String paramCode;
        String value;
        for (String param : params.split(";")) {
            if (!param.contains(":")) {
                throw StatusCodeException.error(StatusCode.E_BAD_REQUEST, "参数格式错误。正确格式【参数:值;参数:值】");
            }
            split = param.split(":");
            if (split.length != 2) {
                throw StatusCodeException.error(StatusCode.E_BAD_REQUEST, "参数格式错误。正确格式【参数:值;参数:值】");
            }
            paramCode = split[0].trim();
            value = split[1].trim();

            for (Map<String, Object> v : functionParamMap.values()) {
                for (Map.Entry<String, Object> entry : v.entrySet()) {
                    if (entry.getKey().split("#")[1].equals(paramCode)) {
                        entry.setValue(value);
                    }
                }
            }
        }
        AtomicInteger atomicInteger = supplementParamsStatusMap.get(sessionId);
        if (null == atomicInteger) {
            supplementParamsStatusMap.put(sessionId, new AtomicInteger(1));
            return;
        }
        atomicInteger.incrementAndGet();
    }

    @KLServiceDefinition(code = "startExecute", name = "开始执行", description = "开始执行")
    @KLServiceResult(code = "supplementParams", name = "补充必要参数", dataType = "NOTHING", description = "补充必要参数")
    public void startExecute(@KLServiceParameter(code = "sessionId", name = "会话id", description = "会话id", dataType = "STRING", extraInfos = {"isRequired:true"}) String sessionId) {
        if (this.sessioThreadMap.get(sessionId).isEmpty()) {
            throw StatusCodeException.error(StatusCode.E_BAD_REQUEST, "仅能启动处于待执行状态的任务。");
        }
        this.setStartExecute(sessionId, true);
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

                try {
                    reActAndSaveSession(task, userId, sessionId, settingInfo, eventSink, false);
                } finally {
                    this.functionParameterMap.remove(sessionId);
                    this.nodeParameterMap.remove(sessionId);
                    this.softwareNodeMap.remove(sessionId);
                    this.startExecuteStatusMap.remove(sessionId);
                    this.setStartExecute(sessionId, false);
                }
            });

            return eventSink.asFlux();
        } catch (Exception e) {
            log.error("组装工具信息、记忆信息失败", e);
            return interruptExecutionReturn(eventSink, "组装工具信息、记忆信息失败\\n", sessionId);
        }
    }

    @Override
    public boolean act(QASingle qaSingle, Sinks.Many<String> eventSink, ToolAgent toolAgent, String sessionId) throws Exception {
        // 根据记忆判断规划迭代是否生成了工具调用信息
        if ("stop".equals(ThreadLocalUtil.getExtraInfo("finish_reason"))) {
            log.info("大模型建议停止，取记忆中最后一条数据作为结果返回");
            toolAgent.setAgentState(AgentState.FINISHED);
            toolAgent.buildAndReturn(qaSingle, eventSink);
            return true;
        }

        Function functionCall = qaSingle.getLastMessage().getFunctionCall();
        if (null == functionCall) {
            log.warn("未在软件功能库中找到这个软件，请先完善软件功能库。");
            eventSink.tryEmitNext("未在软件功能库中找到这个软件，请先完善软件功能库。");
            toolAgent.setAgentState(AgentState.FINISHED);
            return false;
        }
        // 递归遍历规划结果包含的待执行工具集合，组织成一个数据格式
        List<Message> copyMessages = BeanUtil.copyToList(qaSingle.getMessages(), Message.class);
        String functionId;
        Function function;
        int index = 1;
        List<String> lackParams = new ArrayList<>();
        List<String> functionIdList = new ArrayList<>();
        for (Message copyMessage : copyMessages) {
            if ("user".equals(copyMessage.getRole())) {
                continue;
            }
            function = copyMessage.getFunctionCall();
            if (function == null) {
                log.warn("消息中functionCall为空，跳过处理");
                continue;
            }
            functionId = function.getName();// 102
            functionIdList.add(functionId);

            eventSink.tryEmitNext("AIAgent的任务规化，需要进行如下操作：");
            Map<String, Object> softwareMap = softwareNodeMap.get(sessionId).get(functionId);
            eventSink.tryEmitNext("在" + softwareMap.get("softwareName"));

            List<String> operationList = (List<String>) softwareMap.get("operation");
            if (operationList == null) {
                throw StatusCodeException.error(StatusCode.E_INTERNAL_ERROR, "软件操作为空");
            }
            Collections.reverse(operationList);
            for (String s : operationList) {
                eventSink.tryEmitNext(index + " " + s);
                index++;
            }

            JSONObject paramJsonObject = new JSONObject(function.getArguments());
            Map<String, Object> map = functionParameterMap.get(sessionId).get(functionId);
            for (Map.Entry<String, Object> entry : map.entrySet()) {
                String key = entry.getKey();
                if (!paramJsonObject.has(key) || paramJsonObject.getString(key).isEmpty()) {
                    lackParams.add(key);
                } else {
                    entry.setValue(paramJsonObject.get(key));
                }
            }
        }

        PlanExecuteAgentResult planExecuteAgentResult = new PlanExecuteAgentResult();

        // 如果超过5分钟没有点击执行，则超时返回
        /*CountDownLatch countDownLatch = new CountDownLatch(COUNT_DOWN);
        int supplementParamsCount = 0;
        while (countDownLatch.getCount() != 0) {
            try {
                // 第一次进来的时候，判断一下
                if (COUNT_DOWN == countDownLatch.getCount() && !needSupplementParameters(eventSink, lackParams)) {
                    break;
                }

                lackParams.clear();
                for (Map<String, Object> value : functionParameterMap.get(sessionId).values()) {
                    for (Map.Entry<String, Object> entry : value.entrySet()) {
                        if (null == entry.getValue()) {
                            lackParams.add(entry.getKey());
                        }
                    }
                }

                if (toolAgent.getCurrentThreadCancelState()) {
                    log.info("任务已取消");
                    break;
                }

                Thread.sleep(1000);
                AtomicInteger atomicInteger = supplementParamsStatusMap.get(sessionId);
                if (null == atomicInteger) {
                    continue;
                }
                // 说明已经补充过参数了，检查一下是否还有未补充的参数
                if (atomicInteger.get() > supplementParamsCount) {

                    if (!needSupplementParameters(eventSink, lackParams)) {
                        break;
                    }
                    supplementParamsCount++;
                }
            } finally {
                countDownLatch.countDown();
            }
        }


        if (countDownLatch.getCount() == 0) {
            planExecuteAgentResult.setOutput("执行超时");
            qaSingle.addMessage(new Message().setRole("tool")
                    .setName("magic")
                    .setContent("执行超时"));
            log.warn("执行结果{}", planExecuteAgentResult.formatResult());

            return true;
        }

        eventSink.tryEmitNext("AIAgent的任务规划\\n");
        eventSink.tryEmitNext("收到信息，信息无缺失，是否开始执行？\\n");
        while (!getExecuteStatus(sessionId) && countDownLatch.getCount() != 0) {
            try {
                Thread.sleep(1000);
                if (toolAgent.getCurrentThreadCancelState()) {
                    log.info("任务已取消");
                    break;
                }
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            } finally {
                countDownLatch.countDown();
            }
        }

        if (countDownLatch.getCount() == 0) {
            planExecuteAgentResult.setOutput("执行超时");
            qaSingle.addMessage(new Message().setRole("tool")
                    .setName("magic")
                    .setContent("执行超时"));
            log.warn("执行结果{}", planExecuteAgentResult.formatResult());

            return true;
        }*/

        Timer timer = new Timer();
        AtomicInteger countAto = new AtomicInteger(0);
        AtomicInteger supplementParamsCountAto = new AtomicInteger(0);
        AtomicBoolean isTimeOut = new AtomicBoolean(false);
        AtomicBoolean isCancel = new AtomicBoolean(false);
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                if (toolAgent.getCurrentThreadCancelState()) {
                    log.info("任务已取消");
                    isCancel.set(true);
                    timer.cancel();
                    return;
                }

                if (countAto.get() > COUNT_DOWN) {
                    log.warn("超过5分钟没有补充参数或者开始执行，设置为超时。");
                    timer.cancel();
                    planExecuteAgentResult.setOutput("执行超时");
                    isTimeOut.set(true);
                    return;
                }

                /*// 第一次进来的时候，判断一下是否需要
                if (0 == countAto.get() && !needSupplementParameters(eventSink, lackParams)) {
                    // 需要补充参数
                    countAto.incrementAndGet();
                    return;
                }
                countAto.incrementAndGet();*/

                lackParams.clear();
                for (Map<String, Object> value : functionParameterMap.get(sessionId).values()) {
                    for (Map.Entry<String, Object> entry : value.entrySet()) {
                        if (null == entry.getValue()) {
                            lackParams.add(entry.getKey());
                        }
                    }
                }

                // 需要补充参数
                if (!lackParams.isEmpty()) {
                    AtomicInteger atomicInteger = supplementParamsStatusMap.get(sessionId);
                    if (null == atomicInteger && countAto.get() == 0) {
                        // 第一次进来，需要补充参数
                        needSupplementParameters(eventSink, lackParams);
                        return;
                    }
                    // 已经补充过参数，检查下是否补充完整
                    if (null != atomicInteger && atomicInteger.get() > supplementParamsCountAto.get()) {

                        if (!needSupplementParameters(eventSink, lackParams)) {
                            // 参数补充完整了，不需要再次补充
                            return;
                        }
                        supplementParamsCountAto.incrementAndGet();
                        return;
                    }
                    // 参数未补充完整，继续等待
                    return;
                }

                eventSink.tryEmitNext("AIAgent的任务规划\\n");
                eventSink.tryEmitNext("收到信息，信息无缺失，是否开始执行？\\n");

                if (!getExecuteStatus(sessionId)) {
                    // 未开始执行，等待
                    return;
                }

                timer.cancel();
            }
        }, 0, 1000L);

        if (isCancel.get()) {
            return true;
        }

        if (isTimeOut.get()) {
            qaSingle.addMessage(new Message().setRole("tool")
                    .setName("planExecute")
                    .setContent(planExecuteAgentResult.formatResult()));
            log.warn("执行结果{}", planExecuteAgentResult.formatResult());

            return true;
        }

        APIResponse<String> generatedExecuteResponse = magicAgentTaskToolsService.generateExecuteParam(ThreadLocalUtil.getAbilityCode(), functionIdList);
        log.info("生成调用山哥工具参数[{}]", ICallToolAbleAgent.objectMapper.writeValueAsString(generatedExecuteResponse));
        List<Map<String, Object>> params = DigitalTwin.objectMapper.readValue(generatedExecuteResponse.getData(), new TypeReference<>() {
        });
        List<Map<String, Object>> maps = new ArrayList<>();

        for (Map<String, Object> param : params) {
            Map<String, Object> copyMap = BeanUtil.copyProperties(param, Map.class);
            Object funId = param.get("functionId");
            Map<String, Object> paramsMap = functionParameterMap.get(sessionId).get(funId.toString());
            Map<String, Object> menuOrParamMap = new HashMap<>();
            for (Map.Entry<String, Object> entry : paramsMap.entrySet()) {
                menuOrParamMap.put(entry.getKey().split("#")[1], entry.getValue());
            }

            Object functionPathObj = copyMap.get("functionPath");
            Object functionParamObj = copyMap.get("functionParam");
            if (null == functionPathObj || null == functionParamObj) {
                log.warn("软件操作路径为空！");
                continue;
            }
            String functionPath = functionPathObj.toString();
            Matcher matcher = pattern.matcher(functionPath);
            if (!matcher.find()) {
                log.warn("软件操作路径[functionPath={}]格式错误！", functionPath);
                continue;
            }
            copyMap.put("functionPath", functionPath.replaceFirst("([^\\\\]+)\\\\", ""));
            copyMap.put("functionParam", functionParamObj.toString().replaceFirst("\\\\", ""));
            copyMap.put("menuOrParam", menuOrParamMap);
            Map<String, Object> map = new HashMap<>();
            map.put("menuOrParam", Map.of("软件名称", matcher.group(1)));
            maps.add(map);
            maps.add(copyMap);
        }

        /*
           [
            {
                "menuOrParam": {
                    "软件名称" : "方舟管理系统"
                }
            },
            {
                "id": "A002",
                "name": "导出工时",
                "functionId": "4234",
                "desc": "登陆工时系统，导出指定月份的工时",
                "functionPath": "工时系统\用户名\密码\月份\导出",
                "functionParam": "\用户名\密码\月份\",
                "menuOrParam": {
                    "用户名": "zhangsan",
                    "密码": "123456",
                    "月份": "2025-05"
                }
            },
            {
                "menuOrParam": {
                    "软件名称" : "阿里邮箱"
                }
            },
            {
                "id": "B001",
                "name": "写邮件",
                "functionId": "4234",
                "desc": "在阿里邮箱中写邮件，添加收件人、主题、附件并发送",
                "functionPath": "写邮件\收件人\主题\添加附件\发送",
                "functionParam": "\收件人\主题\添加附件\",
                "menuOrParam": {
                    "收件人": "zhangsan@126.com",
                    "主题": "5月月报",
                    "添加附件": "2025-05.doc"
                }
            }
            ]
         */

        log.info("调用山哥工具请求序列化结果{}", DigitalTwin.objectMapper.writeValueAsString(maps));
        APIResponse<JSONObject> jsonObjectAPIResponse = magicAgentUserToolsService.executePlan(DigitalTwin.objectMapper.writeValueAsString(maps));
        planExecuteAgentResult.setOutput(jsonObjectAPIResponse.getData().toString());

        qaSingle.addMessage(new Message().setRole("tool")
                .setName("planExecute")
                .setContent(planExecuteAgentResult.formatResult()));
        log.warn("执行结果{}", planExecuteAgentResult.formatResult());

        return true;
    }

    private static boolean needSupplementParameters(Sinks.Many<String> eventSink, List<String> lackParams) {
        if (!lackParams.isEmpty()) {
            eventSink.tryEmitNext("您需补充提供如下信息");
            for (int i = 0; i < lackParams.size(); i++) {
                eventSink.tryEmitNext(i + 1 + " " + lackParams.get(i).split("#")[1]);
            }
            return true;
        }
        return false;
    }

    @Override
    public List<Map<String, Object>> generateFunctionCallTools(String task, JSONObject settingInfo, String userId, ToolAgent toolAgent, String sessionId) throws Exception {
        List<Map<String, Object>> result = new ArrayList<>();

        // 根据叶子节点查询前序节点信息
        DigitalTwin software = DigitalTwinManager.getInstance().getEntity("Software");
        if (software == null) {
            throw StatusCodeException.error(StatusCode.E_SERVICE_UNAVAILABLE, "Software实例不存在");
        }

        // 向量检索
        LocalStoreInfo vectorStoreInfo = LocalStoreInfo.builder()
                .abilityCode(ThreadLocalUtil.getAbilityCode())
                .twinCode("Software")
                .build();

        try (DigitalEntityReserver ignore = new DigitalEntityReserver(vectorStoreInfo)) {
            KVCollection kvCollection = new KVCollection();
            JSONObject dataParamJSONObject = new JSONObject();
            dataParamJSONObject.put("searchParam", task);
            dataParamJSONObject.put("userId", Integer.parseInt(userId));
            dataParamJSONObject.put("limit", 10);
            kvCollection.put("dataParam", new BasicJSON(dataParamJSONObject));
            kvCollection.put("operateType", new BasicInteger(5));
            // 根据用户问题向量召回叶子节点数据
            DataSet dataSet = (DataSet) software.executeService("SERV_manticoreSearch", kvCollection);
            String vectorResult = dataSet.getFirstRow().getStringValue("result");
            if (vectorResult == null) {
                throw StatusCodeException.error(StatusCode.E_INTERNAL_ERROR, "未在软件功能库中找到这个软件，请先完善软件功能库。");
            }
            log.info("向量检索结果{}", vectorResult);
            JSONObject vectorJSONObject = new JSONObject(vectorResult);
            if (!vectorJSONObject.has("hits")) {
                throw StatusCodeException.error(StatusCode.E_INTERNAL_ERROR, "未在软件功能库中找到这个软件，请先完善软件功能库。");
            }
            JSONObject hits = vectorJSONObject.getJSONObject("hits");
            if (!hits.has("hits")) {
                throw StatusCodeException.error(StatusCode.E_INTERNAL_ERROR, "未在软件功能库中找到这个软件，请先完善软件功能库。");
            }
            JSONArray hitsArray = hits.getJSONArray("hits");
            for (int i = 0; i < hitsArray.length(); i++) {
                JSONObject hitsArrayJSONObject = hitsArray.getJSONObject(i);
                JSONObject sourceJSONObject = hitsArrayJSONObject.getJSONObject("_source");
                double _knn_dist = hitsArrayJSONObject.getDouble("_knn_dist");
                if (_knn_dist >= 0.5) {
                    continue;
                }
                String softwareEntityCode = sourceJSONObject.getString("entity_code");
                String softwareFunctionId = sourceJSONObject.getString("node_id");
                String nodeDescribe = sourceJSONObject.getString("node_describe");

                LocalStoreInfo dataListStoreInfo = LocalStoreInfo.builder()
                        .abilityCode(ThreadLocalUtil.getAbilityCode())
                        .twinCode("Software")
                        .entityCode(softwareEntityCode)
                        .build();

                try (DigitalEntityReserver ignored = new DigitalEntityReserver(dataListStoreInfo)) {
                    // 根据功能id查找功能信息
                    JSONObject funTreeJSONObject = software.dataDetailsByKeyValue("PROP_functionTree", "Attr_functionId", softwareFunctionId);
                    if (null == funTreeJSONObject || funTreeJSONObject.isEmpty()) {
                        log.error("数据表中未找到[functionId={}]功能信息", softwareFunctionId);
                        continue;
                    }

                    JSONArray dataQueryList = software.dataQueryList(1, 1000, null, "PROP_functionParam");
                    JSONArray funParamJsonArray = null;
                    if (null != dataQueryList && !dataQueryList.isEmpty()) {
                        funParamJsonArray = dataQueryList.getJSONObject(0).getJSONArray("result");
                    }

                    PlanExecuteFunction currentFun = getCurrentFun(softwareFunctionId, funTreeJSONObject, funParamJsonArray, softwareEntityCode, sessionId, nodeDescribe);

                    PlanExecuteFunction fullPathNode = buildFullPathNode(currentFun, funTreeJSONObject, funParamJsonArray, software, sessionId);
                    result.add(BeanUtil.beanToMap(fullPathNode));
                }
            }
        }

        return result;
    }

    /**
     * 递归查询：根据功能点id查询父节点id，并组织全路径节点参数及描述信息为JSONObject
     *
     * @param currentFun
     * @param funTreeJSONObject
     * @param funParamJsonArray
     * @param software
     * @return
     */
    private PlanExecuteFunction buildFullPathNode(PlanExecuteFunction currentFun, JSONObject funTreeJSONObject, JSONArray funParamJsonArray, DigitalTwin software, String sessionId) throws Exception {
        String functionId = funTreeJSONObject.getString("ATTR_FUNCTIONID");
        List<String> pids = new ArrayList<>();
        String pid = funTreeJSONObject.getString("ATTR_PID");
        List<String> nodes = new ArrayList<>();
        while (pid != null && !"0".equals(pid)) {
            pids.add(pid);
            JSONObject parentJsonObject = software.dataDetailsByKeyValue("PROP_functionTree", "Attr_functionId", pid);

            if (null == parentJsonObject || parentJsonObject.isEmpty()) {
                break;
            }
            pid = parentJsonObject.getString("ATTR_PID");
            nodes = (List<String>) softwareNodeMap.get(sessionId).get(functionId).get("operation");
            nodes.add(parentJsonObject.getString("ATTR_NAME"));
        }

        nodes.remove(nodes.size() - 1);
        if (pids.isEmpty()) {
            return currentFun;
        }

        PlanExecuteFunction.FunctionDTO function = currentFun.getFunction();
        PlanExecuteFunction.FunctionDTO.ParametersDTO parameters = function.getParameters();

        if (null == funParamJsonArray || funParamJsonArray.isEmpty()) {
            return currentFun;
        }
        Map<String, Object> properties;
        List<String> required;
        if (null == parameters) {
            properties = new HashMap<>();
            required = new ArrayList<>();
            parameters = new PlanExecuteFunction.FunctionDTO.ParametersDTO(properties, required);
            function.setParameters(parameters);
        }

        required = parameters.getRequired();
        properties = parameters.getProperties();
        Map<String, Object> paramInfo;

        for (String p : pids) {
            for (Object o : funParamJsonArray) {
                JSONObject jsonObject = (JSONObject) o;

                if (!p.equals(jsonObject.getString("ATTR_FUNCTIONID"))) {
                    continue;
                }
                paramInfo = new HashMap<>();
                paramInfo.put("type", "string");
                if (jsonObject.has("ATTR_DESCRIPTION")) {
                    paramInfo.put("description", jsonObject.getString("ATTR_DESCRIPTION"));
                }
                properties.put(p + "#" + jsonObject.getString("ATTR_PARAMNAME"), paramInfo);

                required.add(p + "#" + jsonObject.getString("ATTR_PARAMNAME"));

                nodeParameterMap.get(sessionId).get(functionId).add(jsonObject.getString("ATTR_PARAMNAME"));
                functionParameterMap.get(sessionId).get(functionId).put(p + "#" + jsonObject.getString("ATTR_PARAMNAME"), null);
            }
        }
        return currentFun;
    }

    private PlanExecuteFunction getCurrentFun(String functionId, JSONObject funTreeJson, JSONArray funParamJsonArray, String softwareEntityCode, String sessionId, String nodeDescribe) {
        /*
         * """
         * {
         * 	"function_id": {
         * 		"type": "function",
         * 		"function": {
         * 			"name": "terminate工具",
         * 			"description": "Need clarification before proceeding further.",
         * 			"parameters": {
         * 				"properties": {
         * 					"function_id + status": {
         * 						"type": "string",
         * 						"description": "状态：成功-success",
         * 						"default": "success"
         * 					     },
         * 					"function_id + id": {
         * 						"type": "string",
         * 						"description": "状态：成功-success",
         *                      "default": "success"
         *                    }},
         * 				"required": [
         * 					"function_id + status",
         * 					"function_id + id"
         * 				]
         *            }
         *        }
         *    }
         * }
         * """
         */
        PlanExecuteFunction.FunctionDTO.ParametersDTO parametersDTO = new PlanExecuteFunction.FunctionDTO.ParametersDTO();
        Map<String, Object> properties = new HashMap<>();
        parametersDTO.setProperties(properties);
        List<String> required = new ArrayList<>();
        parametersDTO.setRequired(required);

        PlanExecuteFunction.FunctionDTO functionDTO = new PlanExecuteFunction.FunctionDTO();
        functionDTO.setParameters(parametersDTO);
        functionDTO.setName(functionId);
        functionDTO.setDescription(nodeDescribe);

        PlanExecuteFunction toolCodeDTO = new PlanExecuteFunction();
        toolCodeDTO.setFunction(functionDTO);
        toolCodeDTO.setType("function");

        functionParameterMap.computeIfAbsent(sessionId, k -> new HashMap<>()).computeIfAbsent(functionId, k -> new HashMap<>());
        nodeParameterMap.computeIfAbsent(sessionId, k -> new HashMap<>()).computeIfAbsent(functionId, k -> new ArrayList<>());
        Map<String, Object> sortwareMap = softwareNodeMap.computeIfAbsent(sessionId, k -> new HashMap<>()).computeIfAbsent(functionId, k -> new HashMap<>());
        sortwareMap.put("softwareName", digitalTwinEntityMapper.queryEntityByCode(softwareEntityCode).getEntityName());
        sortwareMap.put("operation", Lists.newArrayList(funTreeJson.getString("ATTR_NAME")));

        if (null == funParamJsonArray || funParamJsonArray.isEmpty()) {
            return toolCodeDTO;
        }
        Map<String, Object> paramInfo;
        for (Object o : funParamJsonArray) {
            JSONObject jsonObject = (JSONObject) o;

            if (!functionId.equals(jsonObject.getString("ATTR_FUNCTIONID"))) {
                continue;
            }

            paramInfo = new HashMap<>();
            paramInfo.put("type", "string");
            if (jsonObject.has("ATTR_DESCRIPTION")) {
                paramInfo.put("description", jsonObject.getString("ATTR_DESCRIPTION"));
            }
            properties.put(functionId + "#" + jsonObject.getString("ATTR_PARAMNAME"), paramInfo);

            required.add(functionId + "#" + jsonObject.getString("ATTR_PARAMNAME"));

            nodeParameterMap.get(sessionId).get(functionId).add(jsonObject.getString("ATTR_PARAMNAME"));
            functionParameterMap.get(sessionId).get(functionId).put(functionId + "#" + jsonObject.getString("ATTR_PARAMNAME"), null);
        }

        return toolCodeDTO;
    }
}
