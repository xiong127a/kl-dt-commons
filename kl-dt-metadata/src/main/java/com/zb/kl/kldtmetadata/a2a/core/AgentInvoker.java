package com.zb.kl.kldtmetadata.a2a.core;

import io.a2a.spec.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 
 * @date 2025/4/30 22:43
 * @desc agent invoker, used by TaskManager eg. InMemoryTaskManager
 */
public interface AgentInvoker {

    /**
     * agent支持的输出模�?
     *
     * @return 为空表示输出模式不限�?
     */
    default List<String> acceptOutputModes() {
        return List.of();
    }

    /**
     * 设置 默认返回任务快照历史数量
     *
     * @return 默认返回任务快照历史数量
     */
    default int returnTaskHistoryNum() {
        return 5;
    }

    /**
     * invoke agent: agent will handle request and return Artifact list
     *
     * @param request     SendMessageRequest
     * @param abilityCode
     * @param entityCode
     * @param userId
     * @param satoken
     * @return Artifact list
     */
    Mono<List<Artifact>> invoke(SendMessageRequest request, String abilityCode, String entityCode, String userId, String satoken);

    /**
     * invoke agent: agent will handle request and return StreamData one by one
     *
     * @param request     SendStreamingMessageRequest
     * @param abilityCode
     * @param entityCode
     * @param userId
     * @param satoken
     * @return flux StreamData
     */
    Flux<?> invokeStream(SendStreamingMessageRequest request, String abilityCode, String entityCode, String userId, String satoken);

    Boolean cancelTask(CancelTaskRequest CancelTaskRequest,String abilityCode, String entityCode, String userId);

    default String extractUserQuery(MessageSendParams ps) {
        List<Part<?>> parts = ps.message().getParts();
        return parts.stream()
                .filter(p -> p instanceof TextPart)
                .map(p -> ((TextPart) p).getText())
                .collect(Collectors.joining("\n"));
    }
}
