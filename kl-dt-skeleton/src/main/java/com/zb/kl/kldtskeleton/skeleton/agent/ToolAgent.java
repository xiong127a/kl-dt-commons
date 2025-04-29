package com.zb.kl.kldtskeleton.skeleton.agent;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSON;
import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtmetadata.utils.JSONUtilities;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystem;
import com.zb.kl.kldtskeleton.llm.Message;
import com.zb.kl.kldtskeleton.llm.tool.Function;
import com.zb.kl.kldtskeleton.llm.tool.QASingle;
import com.zb.kl.kldtskeleton.llm.tool.ToolCall;
import com.zb.kl.kldtskeleton.managers.DigitalSystemManager;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import lombok.AccessLevel;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONArray;
import org.json.JSONObject;
import reactor.core.publisher.Sinks;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 工具智能体
 */
@Slf4j
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ToolAgent extends AiAgent {

    private String name = "toolcall";
    private String description = "an agent that can execute tool calls";
    private String system_prompt;
    //private ToolCollection available_tools; // 默认添加CreateChatCompletion和Terminate
    private String tool_choices = "auto"; // 可选值为：none、auto、required
    private List<String> special_tool_names; // 默认["Terminate"]
    private List<ToolCall> tool_calls;
    private int max_steps = 30; // 默认 30
    private int current_step; // 默认 0

    /**
     * 规划
     * @return
     */
    private boolean think(List<QASingle> copyQASingles, String llmCode, Message sysMessage, List<Map<String, Object>> funcList,
                          QASingle qaSingle, Sinks.Many<String> eventSink, String sessionId) {
        DigitalSystem<?> llmDigitalSystem = DigitalSystemManager.getInstance().getEntity(llmCode);
        if (llmDigitalSystem == null) {
            log.error("数据源实例[id={}]不存在", llmCode);
            throw StatusCodeException.error(StatusCode.E_NOT_FOUND, String.format("数据源实例[id=%s]不存在", llmCode));
        }

        List<Message> allMessages = new ArrayList<>();
        allMessages.add(sysMessage);
        for (QASingle qa : copyQASingles) {
            List<Message> messages = qa.getMessages();
            if (messages != null && !messages.isEmpty()) {
                allMessages.addAll(BeanUtil.copyToList(messages, Message.class));
            }
        }
        allMessages.addAll(BeanUtil.copyToList(qaSingle.getMessages(), Message.class));
        DataSet dataSet;
        try {
            KVCollection params = new KVCollection();
            params.setStringValue("content", JSON.toJSONString(allMessages));
            params.setStringValue("tools", JSON.toJSONString(funcList));

            if (this.threadCancelMap.getOrDefault(String.valueOf(Thread.currentThread().getId()), false)) {
                log.info("任务已取消");
                return true;
            }
            log.info("请求大模型的数据{}", JSON.toJSONString(params));
            dataSet = (DataSet) llmDigitalSystem.executeService("chatNoStreamOrigin", params);
            if (this.threadCancelMap.getOrDefault(String.valueOf(Thread.currentThread().getId()), false)) {
                log.info("任务已取消");
                return true;
            }

            if (dataSet == null) {
                throw new IllegalStateException("大模型返回数据集为空");
            }
        } catch (Exception e) {
            log.error("请求大模型错误", e);
            throw StatusCodeException.error(StatusCode.E_SERVICE_UNAVAILABLE, "请求大模型错误", e);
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

        JSONObject messageJSONObject = choice.optJSONObject("message");
        ThreadLocalUtil.setExtraInfo("finish_reason", choice.optString("finish_reason"));
        JSONArray functionsJsonArray = messageJSONObject.optJSONArray("tool_calls");
        String content = messageJSONObject.optString("content");

        // 优化判断逻辑顺序
        boolean hasFunctions = functionsJsonArray != null && !functionsJsonArray.isEmpty();
        boolean hasContent = content != null && !content.isEmpty();

        if (!hasFunctions && !hasContent) {
            log.warn("大模型返回方法调用集合为空，并且内容为空，没有需要调用的工具");
            return false;
        }

        if (hasContent) {
            // think下去掉一个换行符
            String aiThink = content.replace("\n</think>\n\n", "\n</think>\n")
                    // 返回前端数据换行符转译
                    .replace("\n", "\\n");
            // 去掉```xml及其以后得内容
            if (aiThink.contains("```xml")) {
                aiThink = aiThink.substring(0, aiThink.indexOf("```xml"));
            }

            if (null != eventSink) eventSink.tryEmitNext("AIAgent 的思考:" + aiThink);
        }
        if (hasFunctions) {
            StringBuilder toolMsg = new StringBuilder("AIAgent选择了")
                    .append(functionsJsonArray.length())
                    .append("个工具，工具准备中：\\n");
            if (null != eventSink) eventSink.tryEmitNext(toolMsg.toString());

            for (Object o : functionsJsonArray) {
                if (!(o instanceof JSONObject)) { // 增加类型检查
                    log.warn("非法的工具调用格式: {}", o);
                    continue;
                }
                JSONObject functionJson = (JSONObject) o;
                JSONObject funcInfo = functionJson.optJSONObject("function");
                if (funcInfo == null) {
                    log.warn("缺失function节点: {}", functionJson);
                    continue;
                }

                String name = funcInfo.getString("name");
                String arguments = funcInfo.getString("arguments");
                qaSingle.addMessage(new Message().setRole("assistant")
                        .setContent(content)
                        .setFunctionCall(new Function().setName(name).setArguments(arguments)));

                if (null != eventSink) eventSink.tryEmitNext("* `" + name + "`\\n");
            }
            return true;
        }

        // 去掉```xml及其以后得内容
        String qaContent;
        if (!content.contains("```xml")) {
            qaContent = content;
        } else {
            qaContent = content.substring(0, content.indexOf("```xml"));
        }
        qaSingle.addMessage(new Message().setRole("assistant").setContent(qaContent));
        return true;
    }
    /**
     * 执行
     * @return
     */
    public String act() {
        return null;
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