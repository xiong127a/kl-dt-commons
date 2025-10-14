package com.zb.kl.kldtskeleton.service;

import reactor.core.publisher.Flux;

/**
 * @date 2025/4/28 17:22
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
public interface IPlanAbleAgent {
    //规划能力相关的内置实现
    String STEP_FORMAT = "执行步骤 %d/%d\\n";
    String STUCK_PROMPT = "观察到重复反应。考虑新的策略，避免重复已经尝试过的无效路径。";
    String PLAN_SYSTEM_MSG = "你是一名规划助理。制定一个简洁、可操作的计划，包括明确的步骤。关注关键里程碑，而不是详细的子步骤。优化以提高清晰度和效率。";
    String MSG = "制定一个合理的计划，明确完成任务的步骤：%s";

    Flux<String> executeTaskWithPlan(String task, String userId, String sessionId, String satoken, String agentEntityCode);
}
