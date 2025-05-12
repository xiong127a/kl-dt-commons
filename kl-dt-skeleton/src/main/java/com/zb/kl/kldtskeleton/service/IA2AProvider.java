package com.zb.kl.kldtskeleton.service;

import com.zb.kl.kldtmetadata.a2a.domain.entity.AgentCard;
import com.zb.kl.kldtmetadata.a2a.domain.entity.TaskStatus;

/**
 * @date 2025/5/9 17:51
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
public interface IA2AProvider {

    AgentCard getAgentCard();

    boolean cancelTask(String taskId);

    TaskStatus getTaskStatus(String taskId);



}
