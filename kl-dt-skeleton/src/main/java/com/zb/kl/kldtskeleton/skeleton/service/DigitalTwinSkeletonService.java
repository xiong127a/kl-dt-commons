package com.zb.kl.kldtskeleton.skeleton.service;


import com.zb.kl.kldtcommons.entity.DigitalTwinEntity;
import com.zb.kl.kldtmetadata.types.basictypes.APIResponse;

/**
 * 孪生体骨架服务类
 */
public interface DigitalTwinSkeletonService {

    /**
     * 实体入向量库
     * @param digitalTwinEntity
     * @return
     */
    APIResponse<Object> saveEntityToVectorDB(DigitalTwinEntity digitalTwinEntity);

}