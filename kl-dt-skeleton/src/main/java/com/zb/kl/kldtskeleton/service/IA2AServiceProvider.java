package com.zb.kl.kldtskeleton.service;


import io.a2a.spec.PushNotificationConfig;
import io.a2a.spec.Task;
import reactor.core.Disposable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;

import java.util.concurrent.CountDownLatch;

/**
 * A2A服务定义
 */
public interface IA2AServiceProvider {

    /**
     * 获取A2A信息
     * @return
     */
    String agentCard();

    /**
     * 阻塞式执行任务
     * @param task
     * @param userId
     * @param sessionId
     * @param satoken
     * @param withPlan
     * @param historicalQuantity
     * @param agentEntityCode
     * @return
     */
    Mono<String> executeTaskBlock(String task, String userId, String sessionId, String satoken, Boolean withPlan, Integer historicalQuantity, String agentEntityCode);

    /**
     * 流式执行任务
     * @param task
     * @param userId
     * @param sessionId
     * @param satoken
     * @param withPlan
     * @param historicalQuantity
     * @param agentEntityCode
     * @return
     */
    Flux<String> executeTask(String task, String userId, String sessionId, String satoken, Boolean withPlan, Integer historicalQuantity, String agentEntityCode);

    /**
     * 重新订阅任务
     * @param task
     * @param userId
     * @param sessionId
     * @return
     */
    Flux<String> resubscribe(String task, String userId, String sessionId);

    /**
     * 获取任务状态
     * @param taskId
     * @param historyLength
     * @return
     */
    Task getTask(String taskId, Integer historyLength);

    /**
     * 取消任务
     *
     * @param taskId
     * @param sessionId
     * @return
     */
    boolean cancelTask(String taskId, String sessionId);

    /**
     * 发送订阅通知数据
     * @param request
     * @param task
     * @param userId
     * @param sessionId
     */
    boolean sendPushNotification(PushNotificationConfig request, String task, String userId, String sessionId);

    /**
     * 接收订阅通知数据
     * @param taskId
     * @param task
     * @param userId
     * @param sessionId
     */
    void receivePushNotification(String taskId, String task, String userId, String sessionId);

    default void detectTaskCancelState(Sinks.Many<String> eventSink, Disposable disposable, Object a2aUrl, CountDownLatch latch, long threadId) throws InterruptedException {

    }

}
