package com.zb.kl.kldtskeleton.skeleton.service;


import com.zb.kl.kldtmetadata.types.basictypes.APIResponse;
import org.json.JSONObject;

/**
 * <p>
 * 知识图谱 服务类
 * </p>
 */
public interface KnowledgeGraphService{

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

}