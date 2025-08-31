
package com.zb.kl.kldtppp.graphdb;


import com.zb.kl.kldtcommons.utils.response.Response;
import com.zb.kl.kldtppp.entity.dto.*;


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

    /**
     * 删除孪生体实体表
     * @param request
     * @return
     */
    public abstract Response deleteTwinEntity(TwinEntityCreateDto request);

    /**
     * 创建孪生体实体关系表
     * @param request
     * @return
     */
    public abstract Response createTwinEntityRela(TwinEntityRelaCreateDto request);

    /**
     * 插入孪生体实体数据
     * @param request
     * @return
     */
    public abstract Response insertTwinEntityData(TwinEntityDataInsertDto request);

    public abstract Response insertTwinEntityRelaData(TwinEntityRelaDataInsertDto request);

    public abstract Response executeNGQL(NGQLQueryDto request);

    public abstract Response deleteTwinEntityRelaData(TwinEntityRelaDataDeleteDto request);

    public abstract Response getRelaEntitys(TwinEntityRelaDataQueryDto request);
}

