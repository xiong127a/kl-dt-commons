package com.zb.kl.kldtskeleton.service;


import com.zb.kl.kldtmetadata.a2a.domain.entity.PushNotificationConfig;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * A2A服务定义
 */
public interface IA2AServiceProvider {

    /**
     * 执行任务
     * @param task
     * @param userId
     * @param sessionId
     * @return
     */
    Mono<String> receiveTask(String task, String userId, String sessionId);

    /**
     * 订阅任务
     * @param task
     * @param userId
     * @param sessionId
     * @return
     */
    Flux<String> receiveSubscribe(String task, String userId, String sessionId);

    /**
     * 重新订阅任务
     * @param task
     * @param userId
     * @param sessionId
     * @return
     */
    Flux<String> resubscribe(String task, String userId, String sessionId);

    /**
     * 取消任务
     *
     * @param taskId
     * @param task
     * @param userId
     * @param sessionId
     * @return
     */
    void cancelTask(String taskId, String task, String userId, String sessionId);

    /**
     * 发送订阅通知数据
     * @param request
     * @param task
     * @param userId
     * @param sessionId
     */
    void sendPushNotification(PushNotificationConfig request, String task, String userId, String sessionId);

    /**
     * 接收订阅通知数据
     * @param taskId
     * @param task
     * @param userId
     * @param sessionId
     */
    void receivePushNotification(String taskId, String task, String userId, String sessionId);

}
