
package com.zb.kl.kldtppp.graphdb;


import com.zb.kl.kldtcommons.utils.response.Response;
import com.zb.kl.kldtppp.entity.dto.*;
import com.zb.kl.kldtppp.entity.dto.nebula.*;

import java.util.List;


/**
 * 图数据库操作
 */
public abstract class GraphDBOperations {

    /**
     * 创建能力中心
     * @param request
     * @return
     */
    public abstract Response createAbilityCenter(AbilityCenterCreateDto request);

    /**
     * 删除能力中心
     * @param request
     * @return
     */
    public abstract Response deleteAbilityCenter(AbilityCenterCreateDto request);

    /**
     * 创建孪生体实体
     * @param request
     * @return
     */
    public abstract Response createTwinEntity(TwinEntityCreateDto request);

    public abstract Response deleteTwinEntityData(TwinEntityDataInsertUpdateDto request);

    /**
     * 删除孪生体实体表
     * @param request
     * @return
     */
    public abstract Response dropTwinEntity(TwinEntityCreateDto request);

    /**
     * 创建孪生体实体关系表
     * @param request
     * @return
     */
    public abstract Response createTwinEntityRela(TwinEntityRelaCreateDto request);

    /**
     * 更新孪生体实体表
     * @param request
     * @return
     */
    public abstract Response addTagColumns(TwinEntityCreateDto request);

    /**
     * 插入孪生体实体数据
     * @param request
     * @return
     */
    public abstract Response insertTwinEntityData(TwinEntityDataInsertUpdateDto request);

    /**
     * 更新VERTEX
     * @param request
     * @return
     */
    public abstract Response updateTwinEntityData(TwinEntityDataInsertUpdateDto request);

    public abstract Response insertTwinEntityRelaData(TwinEntityRelaDataInsertDto request);

    public abstract Response executeNGQL(NGQLQueryDto request);

    /**
     * 通过起点和终点删除关系数据
     * @param request
     * @return
     */
    public abstract Response deleteTwinEntityRelaData(TwinEntityRelaDataDeleteDto request);

    /**
     * 删除实体出点和入点双向关系
     * @param request
     * @return
     */
    public abstract Response deleteTwinEntityRelaDataInAndOut(String entityCode);

    public abstract Response getRelaEntitys(TwinEntityRelaDataQueryDto request);

    /*********************************知识图谱(Knowlesge)本体相关-START*********************************************/
    /**
     * 创建知识图谱关系表EDGE
     * @param request
     * @return
     */
    public abstract Response createKnowledgeGraphEdge(KnowledgeGraphEdgeCreateDto request);

    /**
     * 查询EDGE数据量
     * @param request
     * @return
     */
    public abstract int getEdgeCount(String edgeName, String whereCondition);

    /**
     * 【知识图谱】-查询EDGE表的字段,包含定义
     * @param request
     * @return
     */
    public abstract Response getKnowledgeGraphEdgeColumns(KnowledgeGraphEdgeCreateDto request);

    /**
     * 查询关系属性字段
     * @param request
     * @return
     */
    public abstract Response getRelationProperties(KnowledgeGraphEdgeCreateDto request);

    /**
     * 【知识图谱】-查询EDGE表的字段编码code
     * @param request
     * @return
     */
    public abstract List<String> getKnowledgeGraphEdgeColumnCodes(KnowledgeGraphEdgeCreateDto request);

    /**
     * 【知识图谱】-查询TAG表字段
     * @param request
     * @return
     */
    public abstract List<String> getTagColumns(String spaceName, String tagName);

    /**
     * 给【知识图谱】的EDGE TYPE添加字段
     * @param request
     * @return
     */
    public abstract Response addKnowledgeGraphEdgeColumns(KnowledgeGraphEdgeColumnsDto request);

    /**
     * 删除【知识图谱】的EDGE TYPE的字段
     * @param request
     * @return
     */
    public abstract Response deleteKnowledgeGraphEdgeColumns(KnowledgeGraphEdgeColumnsDto request);

    /**
     * 删除知识图谱关系表EDGE
     * @param request
     * @return
     */
    public abstract Response dropKnowledgeGraphEdge(KnowledgeGraphEdgeDropDto request);

    /**
     * 插入知识图谱关系数据
     * @param request
     * @return
     */
    public abstract Response insertKnowledgeGraphEdgeData(KnowledgeGraphEdgeDataInsertDto request);

    /**
     * 查询知识图谱关系数据
     * @param request
     * @return
     */
    public abstract Response getKnowledgeGraphEdgeData(KnowledgeGraphEdgeDataQueryDto request);

    /**
     * 删除知识图谱关系数据
     * @param request
     * @return
     */
    public abstract Response deleteKnowledgeGraphEdgeData(KnowledgeGraphEdgeDataDeleteDto request);
    /*********************************知识图谱(Knowlesge)本体相关-END*********************************************/



    /**
     * 根据实体code查询实体详情
     * @param entityCode
     * @return
     */
    public abstract Response getEntityDetailByEntityCode(String entityCode);


    public abstract Response getEntityDataByTwinCode(String twinCode, String sortBy, String sortOrder, int pageNum, int pageSize);

    public abstract void copyTagDefinition(String nebulaAbilityCenterCode, String sourceTagName, String targetTagName);

    public abstract void copyTagDataByVid(String spaceName, String sourceTagName, String targetTagName, String vid);

}

