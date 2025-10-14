package com.zb.kl.kldtmetadata.a2a.core;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.kldtmetadata.a2a.domain.ValueError;
import com.zb.kl.kldtmetadata.a2a.util.Util;
import io.a2a.server.tasks.TaskStore;
import io.a2a.spec.*;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import javax.annotation.Nullable;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.locks.ReentrantLock;

/**
 *
 */
@Slf4j
public abstract class AbstractTaskManager implements TaskManager {
    protected TaskStore taskStore;
    protected final ReentrantLock lock = new ReentrantLock();
    protected final Map<String, PushNotificationConfig> pushNotificationInfos = new HashMap<>();
    protected final ConcurrentMap<String, LinkedBlockingQueue<StreamingEventKind>> sseEventQueueMap = new ConcurrentHashMap<>();
    protected boolean isClosing;
    protected AgentInvoker agentInvoker;
    protected A2AChatRecordAble a2AChatRecordAble;
    protected ObjectMapper objectMapper;

    public AbstractTaskManager(TaskStore taskStore, AgentInvoker agentInvoker, A2AChatRecordAble a2AChatRecordAble, ObjectMapper objectMapper) {
        this.taskStore = taskStore;
        this.agentInvoker = agentInvoker;
        this.a2AChatRecordAble = a2AChatRecordAble;
        this.objectMapper = objectMapper;
    }

    protected LinkedBlockingQueue<StreamingEventKind> initEventQueue(String taskId, boolean resubscribe) {
        LinkedBlockingQueue<StreamingEventKind> queue = sseEventQueueMap.get(taskId);
        if (queue == null) {
            if (resubscribe) {
                throw new RuntimeException("Task not found for resubscription");
            }
            queue = new LinkedBlockingQueue<>();
            sseEventQueueMap.put(taskId, queue);
        }
        return queue;
    }

    protected void enqueueEvent(String taskId, StreamingEventKind StreamingEventKind) {
        log.debug("enqueueEvent taskId: {}, StreamingEventKind: {}", taskId, StreamingEventKind);
        LinkedBlockingQueue<StreamingEventKind> queue = sseEventQueueMap.get(taskId);
        if (queue == null) {
            throw new RuntimeException("queue not init, taskId: " + taskId);
        }
        if (isClosing) {
            throw new RuntimeException("server is closing");
        }
        queue.offer(StreamingEventKind);
    }

    @Override
    public Flux<StreamingEventKind> dequeueEvent(String taskId) {
        LinkedBlockingQueue<StreamingEventKind> queue = sseEventQueueMap.get(taskId);
        if (queue == null) {
            return Flux.empty();
        }
        log.debug("dequeueEvent taskId: {}, restEventSize: {}", taskId, getRestEventSize(taskId));
        return Flux.<StreamingEventKind>create(sink -> {
                    try {
                        while (true) {
                            //                    log.debug("dequeueEvent taskId: {}, restEventSize: {}", taskId, getRestEventSize(taskId));
                            StreamingEventKind event = queue.take();
                            sink.next(event);
                            if (event instanceof TaskStatusUpdateEvent && ((TaskStatusUpdateEvent) event).isFinal()) {
                                sink.complete();
                                break;
                            }
                        }
                    } catch (InterruptedException e) {
                        sink.error(e);
                    }
                })
                .doOnComplete(() -> sseEventQueueMap.remove(taskId))
                .doOnError(e -> log.error("dequeueEvent taskId: {}, restEventSize: {}, error: {}", taskId, getRestEventSize(taskId), e.getMessage(), e));
    }

    protected long getRestEventSize(String taskId) {
        LinkedBlockingQueue<StreamingEventKind> queue = sseEventQueueMap.get(taskId);
        if (queue == null) {
            return -1;
        }
        return queue.size();
    }

    @Override
    public Mono<GetTaskResponse> onGetTask(GetTaskRequest request) {
        return Mono.fromSupplier(() -> {
            log.info("Getting task {}", request.getId());

            Task task = this.taskStore.get(request.getId().toString());
            if (task == null) {
                return new GetTaskResponse(request.getId(), new TaskNotFoundError());
            }

//            Task taskSnapshot = this.appendTaskHistory(task, request.getParams().getHistoryLength());
            Task taskSnapshot = this.appendTaskHistory(task, null);
            return new GetTaskResponse(request.getId(), taskSnapshot);
        });

    }

    @Override
    public Mono<CancelTaskResponse> onCancelTask(CancelTaskRequest request, String abilityCode, String entityCode, String userId) {
        return Mono.fromSupplier(() -> {
            log.info("Cancelling task: {}", request.getId());
            Task task = this.taskStore.get(request.getId().toString());
            if (task == null) {
                return new CancelTaskResponse(request.getId(), new TaskNotFoundError());
            }
            Boolean cancelTask = agentInvoker.cancelTask(request, abilityCode, entityCode, userId);
            TaskState taskState = cancelTask ? TaskState.CANCELED : TaskState.FAILED;
            return new CancelTaskResponse(request.getId(), new Task.Builder().id(task.getId()).status(new TaskStatus(taskState)).build());
        });
    }

    public JSONRPCErrorResponse validRequest(JSONRPCRequest<MessageSendParams> request) {

        MessageSendParams params = request.getParams();
        // todo a2a 协议config 是非必传
        /*if (!Util.areModalitiesCompatible(params.configuration().acceptedOutputModes(), agentInvoker.acceptOutputModes())) {
            log.warn("Unsupported output mode. Received: {}, Support: {}",
                    params.configuration().acceptedOutputModes(),
                    agentInvoker.acceptOutputModes());
            return Util.newIncompatibleTypesError(request.getId().toString());
        }*/

        return null;
    }

    protected void setPushNotificationInfo(String taskId, PushNotificationConfig info) {
        lock.lock();
        try {
            Task task = this.taskStore.get(taskId);
            if (task == null) {
                throw new ValueError("Task not found for " + taskId);
            }
            this.pushNotificationInfos.put(taskId, info);
        } finally {
            lock.unlock();
        }
    }

    protected void saveTask(MessageSendParams messageSendParams) {
        String taskId = messageSendParams.message().getTaskId();
        log.info("saving task: {}", taskId);

        lock.lock();
        try {
            Task task = this.taskStore.get(taskId);
            if (task == null) {
                taskStore.save(new Task.Builder().id(taskId).contextId(UUID.randomUUID().toString()).status(new TaskStatus(TaskState.SUBMITTED)).build());
                return;
            }

            if (messageSendParams.message() != null) {
                this.taskStore.save(new Task.Builder(task).history(messageSendParams.message()).build());
            }
            if (messageSendParams.configuration() != null) {
                this.setPushNotificationInfo(task.getId(), messageSendParams.configuration().pushNotification());
            }
        } finally {
            lock.unlock();
        }
    }

    protected Task updateStore(String taskId, TaskStatus status, List<Artifact> artifacts) {
        log.info("update Store: {}", taskId);
        lock.lock();
        try {
            Task task = this.taskStore.get(taskId);
            if (task == null) {
                log.error("Task not found for updating the task: {}", taskId);
                throw new ValueError("Task not found: " + taskId);
            }
            Task.Builder builder = new Task.Builder(task);
            builder.status(status);
            if (status.message() != null) {
                builder.history(status.message());
            }
            List<Artifact> list = null;
            if (artifacts != null && !artifacts.isEmpty()) {
                list = task.getArtifacts();
                if (list == null) {
                    list = new ArrayList<>();
                }
                list.addAll(artifacts);
            }
            if (null != list) {
                builder.artifacts(list);
            }

            this.taskStore.save(builder.build());
            return task;
        } finally {
            lock.unlock();
        }
    }

    /**
     * 获取task快照，并返回最多historyLength条历史消�?
     *
     * @param task          the task to copy
     * @param historyLength return history length
     * @return Task snapshot
     */
    protected Task appendTaskHistory(Task task, @Nullable Integer historyLength) {
        Task copy = Util.deepCopyJson(task, Task.class);
        assert copy != null;
        List<Message> hs = copy.getHistory();
        if (hs != null && !hs.isEmpty() && historyLength != null && historyLength > 0) {
            List<Message> lastList = hs.subList(historyLength > hs.size() ? 0 : hs.size() - historyLength, hs.size());
            copy = new Task.Builder(task).history(lastList).build();
        } else {
            copy = new Task.Builder(task).history(new ArrayList<>()).build();
        }
        return copy;
    }

    @Override
    public Mono<Void> closeGracefully() {
        return Mono.fromRunnable(() -> Flux.fromStream(sseEventQueueMap.keySet().stream()).doFirst(() -> isClosing = true).subscribe(sseEventQueueMap::remove));
    }
}
