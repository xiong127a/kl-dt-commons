package com.zb.kl.kldtskeleton.skeleton.service;


import com.zb.kl.kldtcommons.entity.DigitalTwinEntity;
import com.zb.kl.kldtmetadata.types.basictypes.APIResponse;

/**
 * 孪生体骨架服务类
 */
public interface DigitalTwinSkeletonService {

    /**
     * 向量库-保存实体
     * @param digitalTwinEntity
     * @return
     */
    APIResponse<Object> saveEntityToVectorDB(DigitalTwinEntity digitalTwinEntity);

    /**
     * 向量库-更新实体
     * @param entityCode
     * @return
     */
    APIResponse<Object> updateEntityToVectorDB(String entityCode);

    /**
     * 向量库-删除实体
     * @param entityCode
     */
    //APIResponse<Object> deleteVectorDBEntity(String entityCode);
}