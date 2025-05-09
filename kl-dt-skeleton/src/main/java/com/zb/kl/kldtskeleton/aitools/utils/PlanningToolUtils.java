package com.zb.kl.kldtskeleton.aitools.utils;

import cn.hutool.core.convert.Convert;
import com.alibaba.fastjson.JSON;
import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtcommons.entity.dto.Plan;
import com.zb.kl.kldtcommons.entity.dto.PlanStepStatus;
import com.zb.kl.kldtcommons.entity.dto.aitools.ToolResult;
import com.zb.kl.kldtmetadata.metadata.FieldDefinition;
import com.zb.kl.kldtmetadata.metadata.ServiceDefinition;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.kldtmetadata.types.basictypes.IBasicType;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtmetadata.utils.JSONUtilities;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystem;
import com.zb.kl.kldtskeleton.entity.AgentState;
import com.zb.kl.kldtskeleton.llm.Message;
import com.zb.kl.kldtskeleton.llm.tool.QASingle;
import com.zb.kl.kldtskeleton.managers.AiToolsManager;
import com.zb.kl.kldtskeleton.managers.DigitalSystemManager;
import com.zb.kl.kldtskeleton.skeleton.AiToolsModel;
import com.zb.kl.kldtskeleton.skeleton.agent.NewAiAgent;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import lombok.Data;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Sinks;

import java.util.*;

/**
 * @date 2025/4/11 10:58
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Component
@Slf4j
@Data
public class PlanningToolUtils {
    @Getter
    private static Map<String, Plan> plans = new HashMap<>();
    private static String activePlanId;
    private Integer currentStepIndex;
    private static final String PLAN_SYSTEM_MSG = "你是一名规划助理。制定一个简洁、可操作的计划，包括明确的步骤。关注关键里程碑，而不是详细的子步骤。优化以提高清晰度和效率。";
    private static final String MSG = "制定一个合理的计划，明确完成任务的步骤：%s";

    public static String invokePlanningTool(String command, String planId, String title, List<String> steps, Integer stepIndex, String stepStatus, String stepNotes) {

        return switch (command) {
            case "create" -> createPlan(planId, title, steps);
            case "update" -> updatePlan(planId, title, steps);
            case "list" -> listPlans();
            case "get" -> getPlan(planId);
            case "setActive" -> setActivePlan(planId);
            case "markStep" -> markStep(planId, stepIndex, stepStatus, stepNotes);
            case "delete" -> deletePlan(planId);
            default ->
                    throw new RuntimeException("Unrecognized command: " + command + ". Allowed commands are: create, update, list, get, set_active, mark_step, delete");
        };
    }

    public static String deletePlan(String planId) {
        if (planId == null || planId.isEmpty()) {
            throw new RuntimeException("Parameter `planId` is required for command: delete");
        }

        if (!plans.containsKey(planId)) {
            throw new RuntimeException("No plan found with ID: " + planId);
        }

        plans.remove(planId);

        if (planId.equals(activePlanId)) {
            activePlanId = null;
        }

        return "Plan '" + planId + "' has been deleted.";
    }

    public static String markStep(String planId, Integer stepIndex, String stepStatus, String stepNotes) {
        if (planId == null || planId.isEmpty()) {
            if (activePlanId == null) {
                throw new RuntimeException("No active plan. Please specify a plan_id or set an active plan.");
            }
            planId = activePlanId;
        }

        if (!plans.containsKey(planId)) {
            throw new RuntimeException("No plan found with ID: " + planId);
        }

        if (stepIndex == null) {
            throw new RuntimeException("Parameter `step_index` is required for command: mark_step");
        }

        Plan plan = plans.get(planId);
        List<String> steps = plan.getSteps();

        if (stepIndex < 0 || stepIndex >= steps.size()) {
            throw new RuntimeException("Invalid step_index: " + stepIndex + ". Valid indices range from 0 to " + (steps.size() - 1) + ".");
        }

        List<PlanStepStatus> stepStatuses = plan.getStepStatuses();
        List<String> stepNotesList = plan.getStepNotes();

        if (stepStatus != null && !Arrays.asList("not_started", "in_progress", "completed", "blocked").contains(stepStatus)) {
            throw new RuntimeException("Invalid step_status: " + stepStatus + ". Valid statuses are: not_started, in_progress, completed, blocked");
        }

        if (stepStatus != null) {
            stepStatuses.set(stepIndex, PlanStepStatus.fromStatus(stepStatus));
        }

        if (stepNotes != null) {
            stepNotesList.set(stepIndex, stepNotes.replace("\\n", "\n"));
        }

        String result = "* 更新计划 '" + planId + "' 步骤 " + (stepIndex + 1) + "\n\n" + formatPlan(plan);
        log.info(result);
        return result;
    }

    public static String setActivePlan(String planId) {
        if (planId == null || planId.isEmpty()) {
            throw new RuntimeException("Parameter `plan_id` is required for command: set_active");
        }

        if (!plans.containsKey(planId)) {
            throw new RuntimeException("No plan found with ID: " + planId);
        }

        activePlanId = planId;
        return "Plan '" + planId + "' is now the active plan.\n\n" + formatPlan(plans.get(planId));
    }


    public static String getPlan(String planId) {
        if (planId == null || planId.isEmpty()) {
            if (activePlanId == null) {
                throw new RuntimeException("No active plan. Please specify a plan_id or set an active plan.");
            }
            planId = activePlanId;
        }

        if (!plans.containsKey(planId)) {
            throw new RuntimeException("No plan found with ID: " + planId);
        }

        Plan plan = plans.get(planId);
        return formatPlan(plan);
    }


    public static String listPlans() {
        if (plans.isEmpty()) {
            return "No plans available. Create a plan with the 'create' command.";
        }

        StringBuilder output = new StringBuilder("Available plans:\n");
        for (String planId : plans.keySet()) {
            Plan plan = plans.get(planId);
            String currentMarker = planId.equals(activePlanId) ? " (active)" : "";
            long completed = plan.getStepStatuses().stream().filter(planStepStatus -> planStepStatus == PlanStepStatus.COMPLETED).count();
            int total = plan.getSteps().size();
            String progress = completed + "/" + total + " steps completed";
            output.append("• ").append(planId).append(currentMarker).append(": ")
                    .append(plan.getTitle()).append(" - ").append(progress).append("\n");
        }

        return output.toString();
    }

    public static String updatePlan(String planId, String title, List<String> steps) {
        if (planId == null || planId.isEmpty()) {
            throw new RuntimeException("Parameter `plan_id` is required for command: update");
        }

        if (!plans.containsKey(planId)) {
            throw new RuntimeException("No plan found with ID: " + planId);
        }

        Plan plan = plans.get(planId);

        if (title != null && !title.isEmpty()) {
            plan.setTitle(title);
        }

        if (steps != null) {
            if (!steps.stream().allMatch(Objects::nonNull)) {
                throw new RuntimeException("Parameter `steps` must be a list of strings for command: update");
            }

            List<String> oldSteps = plan.getSteps();
            List<PlanStepStatus> oldStatuses = plan.getStepStatuses();
            List<String> oldNotes = plan.getStepNotes();

            List<PlanStepStatus> newStatuses = new ArrayList<>();
            List<String> newNotes = new ArrayList<>();

            for (int i = 0; i < steps.size(); i++) {
                String step = steps.get(i);
                if (i < oldSteps.size() && step.equals(oldSteps.get(i))) {
                    newStatuses.add(oldStatuses.get(i));
                    newNotes.add(oldNotes.get(i));
                } else {
                    newStatuses.add(PlanStepStatus.NOT_STARTED);
                    newNotes.add("");
                }
            }

            plan.setSteps(steps);
            plan.setStepStatuses(newStatuses);
            plan.setStepNotes(newNotes);
        }

        return "Plan updated successfully: " + planId + "\n\n" + formatPlan(plan);
    }

    public static String createPlan(String planId, String title, List<String> steps) {
        if (planId == null || planId.isEmpty()) {
            throw new RuntimeException("Parameter `planId` is required for command: create");
        }

        if (plans.containsKey(planId)) {
            throw new RuntimeException("A plan with ID '" + planId + "' already exists. Use 'update' to modify existing plans.");
        }

        if (title == null || title.isEmpty()) {
            throw new RuntimeException("Parameter `title` is required for command: create");
        }

        if (steps == null || steps.isEmpty() || !steps.stream().allMatch(Objects::nonNull)) {
            throw new RuntimeException("Parameter `steps` must be a non-empty list of strings for command: create");
        }

        // 过滤掉steps中的序号
        for (int i = 0; i < steps.size(); i++) {
            if (steps.get(i).matches("\\d+\\.\\s.*")) {
                steps.set(i, steps.get(i).replaceFirst("\\d+\\.\\s", ""));
            }
        }

        Plan plan = new Plan();
        plan.setPlanId(planId);
        plan.setTitle(title);
        plan.setSteps(steps);
        plan.setStepStatuses(new ArrayList<>(Collections.nCopies(steps.size(), PlanStepStatus.NOT_STARTED)));
        plan.setStepNotes(new ArrayList<>(Collections.nCopies(steps.size(), "")));

        plans.put(planId, plan);
        activePlanId = planId;  // Set as active plan

        return "执行计划制作完成 ID: " + planId + "\n\n" + formatPlan(plan);
    }

    private static String formatPlan(Plan plan) {
        StringBuilder output = new StringBuilder();
        String planTitle = plan.getTitle();
        String planId = plan.getPlanId();

        output.append("任务: ").append(planTitle).append(" (ID: ").append(planId).append(")\n");
        output.append(repeatString("=", output.length())).append("\n\n");

        // Calculate progress statistics
        List<String> steps = plan.getSteps();
        List<PlanStepStatus> stepStatuses = plan.getStepStatuses();
        List<String> stepNotes = plan.getStepNotes();

        int totalSteps = steps.size();
        long completed = stepStatuses.stream().filter(PlanStepStatus.COMPLETED::equals).count();
        long inProgress = stepStatuses.stream().filter(PlanStepStatus.IN_PROGRESS::equals).count();
        long blocked = stepStatuses.stream().filter(PlanStepStatus.BLOCKED::equals).count();
        long notStarted = stepStatuses.stream().filter(PlanStepStatus.NOT_STARTED::equals).count();

        output.append("进度: ").append(completed).append("/").append(totalSteps).append(" 步骤已完成 ");
        if (totalSteps > 0) {
            double percentage = (completed / (double) totalSteps) * 100;
            output.append(String.format("(%.1f%%)\n", percentage));
        } else {
            output.append("(0%)\n");
        }

        output.append("状态: ").append(completed).append(" 已完成, ")
                .append(inProgress).append(" 处理中, ")
                .append(blocked).append(" 阻塞中, ")
                .append(notStarted).append(" 未开始\n\n");
        output.append("步骤:\n");

        // Add each step with its status and notes
        for (int i = 0; i < totalSteps; i++) {
            String step = steps.get(i);
            PlanStepStatus status = stepStatuses.get(i);
            String notes = stepNotes.get(i);

            output.append(i + 1).append(". ").append(status.getMark()).append(" ").append(step).append("\n");
            if (notes != null && !notes.isEmpty()) {
                output.append("步骤").append(i + 1).append("执行结果: ").append(notes).append("\n");
            }
        }

        return output.toString();
    }

    private static String repeatString(String str, int times) {
        StringBuilder repeated = new StringBuilder();
        for (int i = 0; i < times; i++) {
            repeated.append(str);
        }
        return repeated.toString();
    }

    public void execute(String task, String userId, String sessionId, DataSet settingInfo, List<Map<String, Object>> toolsList,
                        Sinks.Many<String> eventSink, List<QASingle> finalMemoryList, NewAiAgent aiAgent) {
        try {
            if (task != null && !task.isEmpty()) {
                activePlanId = "plan_" + System.currentTimeMillis() / 1000;
                createInitialPlan(settingInfo, task, eventSink);

                if (!plans.containsKey(activePlanId)) {
                    log.error("Plan creation failed. Plan ID " + activePlanId + " not found in planning tool.");
                    throw new RuntimeException("Plan creation failed. Plan ID " + activePlanId + " not found in planning tool.");
                }
            }

            while (true) {
                Map.Entry<Integer, Map<String, String>> stepInfoEntry = getCurrentStepInfo(eventSink);
                if (stepInfoEntry == null) {
                    if (null != eventSink)
                        eventSink.tryEmitNext("* 执行完成。\n" + ThreadLocalUtil.getExtraInfo("result"));
                    break;
                }
                currentStepIndex = stepInfoEntry.getKey();
                Map<String, String> stepInfo = stepInfoEntry.getValue();

                if (currentStepIndex == null) {
                    if (null != eventSink) eventSink.tryEmitNext("没有计划可执行");
                    break;
                }
                String stepResult = executeStep(aiAgent, stepInfo, userId, sessionId, settingInfo, toolsList, eventSink, finalMemoryList);
                if (null != eventSink) eventSink.tryEmitNext(stepResult.replace("\n", "\\n"));
            }

            if (null != eventSink) eventSink.tryEmitComplete();
            aiAgent.setAgentState(AgentState.IDLE);
        } catch (Exception e) {
            log.error("Error in PlanningFlow", e);
            if (null != eventSink) aiAgent.interruptExecutionReturn(eventSink, e.getMessage(),sessionId);
        }
    }

    public String markStepCompleted() {
        if (currentStepIndex == null) {
            return "No active step found.";
        }

        try {
            String markStep = markStep(activePlanId, currentStepIndex, PlanStepStatus.COMPLETED.getStatus(), Convert.toStr(ThreadLocalUtil.getExtraInfo("result")));
            log.info("Marked step " + currentStepIndex + " as completed in plan " + activePlanId);
            return markStep;
        } catch (Exception e) {
            log.error("Failed to update plan status: " + e.getMessage());
            return "Failed to update plan status: " + e.getMessage();

//            Map<String, Map<String, Object>> plans = planningTool.getPlans();
//            if (plans.containsKey(activePlanId)) {
//                Map<String, Object> planData = plans.get(activePlanId);
//                List<String> stepStatuses = (List<String>) planData.getOrDefault("step_statuses", new ArrayList<String>());
//
//                while (stepStatuses.size() <= currentStepIndex) {
//                    stepStatuses.add(PlanStepStatus.NOT_STARTED.getValue());
//                }
//
//                stepStatuses.set(currentStepIndex, PlanStepStatus.COMPLETED.getValue());
//                planData.put("step_statuses", stepStatuses);
//            }
        }
    }

    public String executeStep(NewAiAgent aiAgent, Map<String, String> stepInfo, String userId, String sessionId,
                              DataSet settingInfo, List<Map<String, Object>> toolsList, Sinks.Many<String> eventSink, List<QASingle> finalMemoryList) {
        try {
            String planStatus = getPlan(activePlanId);
            String stepText = stepInfo.getOrDefault("text", "Step " + currentStepIndex);

            String stepPrompt = String.format(
                    "目前计划状态:\n%s\n\n你当前的任务:\n你现在正在执行步骤 %d: \"%s\"\n\n请使用合适的工具执行此步骤。当你完成的时候，提供一个执行完成的总结。",
                    planStatus, currentStepIndex + 1, stepText
            );

            try {
                aiAgent.addTask(stepPrompt, userId, sessionId, settingInfo, toolsList, eventSink, finalMemoryList);

                return markStepCompleted();
            } catch (Exception e) {
                log.error("Error executing step " + currentStepIndex + ": " + e.getMessage());
                throw StatusCodeException.error(StatusCode.E_INTERNAL_ERROR, "Error executing step " + currentStepIndex + ": " + e.getMessage());
            }
        } catch (Exception e) {
            log.error("Error preparing execution context: " + e.getMessage());
            throw StatusCodeException.error(StatusCode.E_INTERNAL_ERROR, "Error preparing execution context: " + e.getMessage());
        }
    }

    public void createInitialPlan(DataSet settingInfo, String task, Sinks.Many<String> eventSink) {
        log.info("Creating initial plan with ID: " + activePlanId);

        IBasicType vllmDatasource = settingInfo.getData().getRowValue("vllmDatasource");
        String llmCode = vllmDatasource.getStringValue();
        DigitalSystem<?> llmDigitalSystem = DigitalSystemManager.getInstance().getEntity(llmCode);
        if (llmDigitalSystem == null) {
            log.error("数据源实例[id={}]不存在", llmCode);
            throw StatusCodeException.error(StatusCode.E_NOT_FOUND, String.format("数据源实例[id=%s]不存在", llmCode));
        }

        try {
            KVCollection reqLLMCollection = new KVCollection();
            List<Message> allMessages = new ArrayList<>();
            allMessages.add(new Message().setRole("system").setContent(PLAN_SYSTEM_MSG));
            allMessages.add(new Message().setRole("user").setContent(String.format(MSG, task)));
            reqLLMCollection.setStringValue("content", JSON.toJSONString(allMessages));
            Map<String, Map<String, Object>> internalToolsDefineMap = AiToolsManager.aiToolDefinitions;
            if (internalToolsDefineMap.isEmpty() || null == internalToolsDefineMap.get("planning")) {
                log.error("请求大模型制作执行计划时，工具参数为空");
                throw new IllegalStateException("请求大模型制作执行计划时，工具参数为空");
            }
            Map<String, Object> planning = internalToolsDefineMap.get("planning");
            List<Map<String, Object>> plannings = new ArrayList<>();
            plannings.add(planning);
            reqLLMCollection.setStringValue("tools", JSON.toJSONString(plannings));

            log.info("请求大模型的数据{}", JSON.toJSONString(reqLLMCollection));
            DataSet dataSet = (DataSet) llmDigitalSystem.executeService("chatNoStreamOrigin", reqLLMCollection);
            if (dataSet != null) {
                if (null == dataSet.getFirstRow() || dataSet.getFirstRow().isEmpty()) {
                    log.error("请求大模型制作执行计划出错，生成默认执行计划返回");
                    throw StatusCodeException.error(StatusCode.E_INTERNAL_ERROR, "请求大模型制作执行计划出错，生成默认执行计划返回");
                }
                Object result = dataSet.getFirstRow().getValue("result");
                if (result == null) {
                    throw StatusCodeException.error(StatusCode.E_INTERNAL_ERROR, "大模型返回结果字段为空");
                }
                JSONObject llmResponseJSON = JSONUtilities.readJSON(result.toString());
                log.info("大模型返回数据{}", llmResponseJSON.toString());

                JSONObject choice = llmResponseJSON.optJSONArray("choices")
                        .optJSONObject(0);
                if (choice == null) { // 新增choice校验
                    throw StatusCodeException.error(StatusCode.E_INTERNAL_ERROR, "大模型返回choice格式异常");
                }
                JSONObject function = choice.optJSONObject("message").optJSONArray("tool_calls").getJSONObject(0).getJSONObject("function");

                AiToolsModel aiToolEntity = AiToolsManager.getInstance().getEntity("aiTools");
                KVCollection executeToolKvCollection = new KVCollection();
                JSONObject params = JSONUtilities.readJSON(function.getString("arguments"));
                String functionName = function.getString("name");
                ServiceDefinition serviceDefinition = aiToolEntity.getServiceDefinition(functionName);
                if (null == serviceDefinition) {
                    log.error("工具" + functionName + "执行失败,未找到工具定义，生成默认执行计划返回");
                    throw StatusCodeException.error(StatusCode.E_NOT_FOUND, "* 工具" + functionName + "执行失败,生成默认执行计划返回");
                }
                List<FieldDefinition> fieldDefinitions = serviceDefinition.getParameters();
                for (FieldDefinition fieldDefinition : fieldDefinitions) {
                    String param = fieldDefinition.getCode();
                    Object value = null;
                    if (params.has(param)) {
                        value = params.get(param);
                    }
                    if (null == value) {
                        value = fieldDefinition.getDefaultValue();
                    }

                    if (null == value && fieldDefinition.isRequired()) {
                        log.error("工具{}执行失败，大模型未解析出必填参数值{}，参数：{}", functionName, fieldDefinition.getCode(), param);
                        throw StatusCodeException.error(StatusCode.E_NOT_FOUND,
                                String.format("*工具%s执行失败，大模型未解析出必填参数值%s，参数：%s", functionName, fieldDefinition.getCode(), param));
                    }

                    if ("planId".equals(param)) {
                        value = activePlanId;
                    }
                    executeToolKvCollection.setValue(param, value, DataType.lookup(fieldDefinition.getDataType()));
                }
                ToolResult<?> toolResult = (ToolResult) aiToolEntity.executeService(functionName, executeToolKvCollection);
                String formatResult = toolResult.formatResult();

                if (eventSink != null) eventSink.tryEmitNext("* 执行计划：" + formatResult.replace("\n", "\\n"));
                return;
            }
        } catch (Exception e) {
            log.error("请求大模型错误", e);
        }

        plans.put(activePlanId, Plan.builder()
                .planId("activePlanId")
                .title("任务: " + task.substring(0, Math.min(task.length(), 50)) + (task.length() > 50 ? "..." : ""))
                .steps(List.of("分析请求", "执行任务", "校验结果"))
                .stepStatuses(List.of(PlanStepStatus.NOT_STARTED, PlanStepStatus.NOT_STARTED, PlanStepStatus.NOT_STARTED))
                .stepNotes(List.of("", "", ""))
                .build());
    }

    public Map.Entry<Integer, Map<String, String>> getCurrentStepInfo(Sinks.Many<String> eventSink) {
        if (activePlanId == null || !plans.containsKey(activePlanId)) {
            log.error("Plan with ID " + activePlanId + " not found");
            return null;
        }

        try {
            Plan planData = plans.get(activePlanId);
            List<String> steps = planData.getSteps();
            List<PlanStepStatus> stepStatuses = planData.getStepStatuses();

            for (int i = 0; i < steps.size(); i++) {
                PlanStepStatus status = stepStatuses.get(i);

                if (PlanStepStatus.getActiveStatuses().contains(status)) {
                    Map<String, String> stepInfo = new HashMap<>();
                    stepInfo.put("text", steps.get(i));

                    if (null != eventSink) eventSink.tryEmitNext("* 执行步骤" + (i + 1) + " :" + steps.get(i));

                    return new AbstractMap.SimpleEntry<>(i, stepInfo);
                }
            }

            return null;

        } catch (Exception e) {
            log.error("Error finding current step index: " + e.getMessage());
            return null;
        }
    }


}
