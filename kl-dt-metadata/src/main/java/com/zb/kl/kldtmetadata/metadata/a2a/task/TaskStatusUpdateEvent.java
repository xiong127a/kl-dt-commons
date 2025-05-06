package com.zb.kl.kldtmetadata.metadata.a2a.task;

import java.util.Map;

public class TaskStatusUpdateEvent extends TaskUpdateEvent<TaskStatus> {

    String id;

    TaskStatus message;

    //是否终止任务状态
    boolean finalFlag;

    Map<String, Object> metadata;

}

