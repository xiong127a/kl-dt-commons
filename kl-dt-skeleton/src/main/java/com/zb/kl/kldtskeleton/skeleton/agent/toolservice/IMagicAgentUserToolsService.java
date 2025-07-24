package com.zb.kl.kldtskeleton.skeleton.agent.toolservice;


import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.kldtcommons.entity.MagicAgentUserTools;
import com.zb.kl.kldtcommons.entity.vo.MagicAgentUserToolsVo;
import com.zb.kl.kldtmetadata.types.basictypes.APIResponse;
import com.zb.kl.kldtskeleton.common.PageInfo;
import org.json.JSONObject;

import java.util.List;

/**
 * <p>
 * magic agent智能体工具集 服务类
 * </p>
 */
public interface IMagicAgentUserToolsService extends IService<MagicAgentUserTools> {

    Boolean checkToolExistsByEntityCodeAndToolName(String entityCode, String toolName);

    APIResponse saveMagicAgentUserTool(MagicAgentUserTools magicAgentUserTools);

    APIResponse<String> updateMagicAgentUserToolByToolCode(MagicAgentUserTools vo);

    PageInfo<MagicAgentUserToolsVo> findToolsPageByEntiyCodeAndUserId(String entityCode, String userId, Long pageNo, Long pageSize);

    APIResponse deleteMagicAgentUserToolsByToolCodes(List<String> toolCodes);

    APIResponse<JSONObject> invokeMagicDesk(String method, JSONObject request, String agentType);

    APIResponse<JSONObject> executeMagicTool(String toolId, List<JSONObject> params);

    APIResponse<JSONObject> executePlan(String request);
}