package com.zb.kl.kldtskeleton.service;


import com.zb.kl.kldtmetadata.a2a.domain.entity.AgentCard;
import com.zb.kl.kldtmetadata.a2a.domain.entity.PushNotificationConfig;
import com.zb.kl.kldtmetadata.a2a.domain.entity.TaskStatus;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * A2A服务定义
 */
public interface IA2AServiceProvider {

    /**
     * 获取A2A信息
     * @return
     */
    AgentCard getAgentCard();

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
     * 获取任务状态
     * @param taskId
     * @return
     */
    TaskStatus getTaskStatus(String taskId);

    /**
     * 取消任务
     *
     * @param taskId
     * @param task
     * @param userId
     * @param sessionId
     * @return
     */
    boolean cancelTask(String taskId, String task, String userId, String sessionId);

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

}
