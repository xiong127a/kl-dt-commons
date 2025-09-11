package com.zb.kl.kldtskeleton.skeleton.service;


import com.zb.kl.kldtmetadata.types.basictypes.APIResponse;
import org.json.JSONObject;

import java.util.List;

/**
 * <p>
 * 知识图谱 服务类
 * </p>
 */
public interface KnowledgeGraphService{

    APIResponse<Object> queryKnowledgeGraph(String startTime, String endTime, String queryType, String queryContent);

    /**
     * 创建子图
     *
     * @param organizationId
     * @param subGraphCode
     * @param subGraphName
     * @param subGraphDesc
     * @param notifyURL
     * @param queryParams
     * @return
     */
    public APIResponse<Object> createSubKnowledgeGraph(String abilityCode, String organizationId, String subGraphCode,
                                                       String subGraphName, String subGraphDesc, String notifyURL, JSONObject queryParams
    );

    APIResponse<Object> querySubKnowledgeGraph(String graphCode, String queryContent, List<JSONObject> twinCodeAndProperties);

}