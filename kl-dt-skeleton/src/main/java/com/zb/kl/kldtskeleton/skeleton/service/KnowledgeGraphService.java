package com.zb.kl.kldtskeleton.skeleton.service;


import com.zb.kl.kldtcommons.entity.dto.knowledgeGraph.createSubGraph.RelationPropertyCodeAndValueDto;
import com.zb.kl.kldtcommons.entity.dto.knowledgeGraph.statistics.KGTwinCodeAndPropertiesDto;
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

    /**
     * 查询子图
     * @param graphCode
     * @param queryContent
     * @param twinCodeAndProperties
     * @return
     */
    APIResponse<Object> querySubKnowledgeGraph(String graphCode, String queryContent, List<JSONObject> twinCodeAndProperties);

    /**
     * 通过实体code查实体详情
     * @param entityCode
     * @return
     */
    APIResponse<Object> getEntityDetailByEntityCode(String entityCode);

    /**
     * 通过实体code和关系查关系实体所有属性
     *
     * @param graphCode
     * @param entityCode
     * @param relations
     * @return
     */
    APIResponse<Object> getRelaEntitiesByEntityCodeAndRelation(String graphCode, String entityCode, List<JSONObject> relations);

    /**
     * 查询图谱字段定义
     * @param graphCode
     * @return
     */
    APIResponse<Object> getKnowledgeGraphEdgeSchema(String graphCode);

    /**
     * 通过本体code查询当前本体下所有实体
     * @param twinCode
     * @param sortBy
     * @param sortOrder
     * @param pageNum
     * @param pageSize
     * @return
     */
    APIResponse<Object> getEntityDataByTwinCode(String twinCode, String sortBy, String sortOrder, Integer pageNum, Integer pageSize);

    /**
     * 根据本体code+属性(可选)查所有实体数量
     * @param twinCode
     * @param relations
     * @return
     */
    APIResponse<Object> getEntityNumByTwinCodeAndProperties(List<KGTwinCodeAndPropertiesDto> twinCodeAndProperties);

    /**
     * 通过关系属性统计关系数量
     *
     * @param graphCode
     * @param relations
     * @return
     */
    APIResponse<Object> getEntityNumByGraphCodeAndRelaProperties(String graphCode, List<RelationPropertyCodeAndValueDto> relations);

}