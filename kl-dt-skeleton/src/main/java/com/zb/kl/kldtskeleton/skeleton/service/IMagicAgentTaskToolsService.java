package com.zb.kl.kldtskeleton.skeleton.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.kldtcommons.entity.MagicAgentTaskTools;
import com.zb.kl.kldtmetadata.types.basictypes.APIResponse;
import com.zb.kl.kldtskeleton.common.PageInfo;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * magic agent智能体工具集 服务类
 * </p>
 */
public interface IMagicAgentTaskToolsService extends IService<MagicAgentTaskTools> {

    Boolean checkTaskExistsByEntityCodeAndTaskName(String entityCode, String toolName);

    /**
     * 保存工具任务
     *
     * @param magicAgentTaskTools
     * @param id
     * @return
     */
    APIResponse saveOrUpdateTask(MagicAgentTaskTools magicAgentTaskTools, String id);

    PageInfo<MagicAgentTaskTools> findTasksPageByEntiyCodeAndUserId(String entityCode, String userId, Long pageNo, Long pageSize);

    APIResponse<String> deleteTaskByIds(String entityCode, List<String> idList);

    APIResponse<String> updateTaskById(MagicAgentTaskTools magicAgentTaskTools);

    APIResponse<String> generateFunctionTree(String abilityCode, String entityCode, String logPath, String taskId, String userId, String softwareName, String softwareDesc);

    List<Map<String, Object>> getFunctionPath(String id);

    String getFunctionPathDesc(String id);

    APIResponse<String> deleteDataTables(String abilityCode, String entityCode, String taskId);

    APIResponse<String> generateExecuteParam(String abilityCode, List<String> functionIdList);

    APIResponse deleteNode(String entityCode, String id, String treeJson);
}