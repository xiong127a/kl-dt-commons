package com.zb.kl.kldtmetadata.metadata.a2a.task;

import java.util.Map;

public abstract class TaskUpdateEvent<T> {

    private String id;
    private T message; // TaskStatusUpdateEvent or TaskArtifactUpdateEvent
    private boolean finalFlag; // 是否是任务的最终更新
    private Map<String, Object> metadata;

}
