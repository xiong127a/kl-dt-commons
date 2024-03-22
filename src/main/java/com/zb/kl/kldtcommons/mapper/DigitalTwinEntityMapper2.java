package com.zb.kl.kldtcommons.mapper;

import com.zb.kl.kldtcommons.entity.DigitalTwinEntity;

/**
 * @date 2024/3/5 17:55
 * @author chenghuikang
 * @version 1.0
 * @description 孪生体实体持久化接口
 **/
public interface DigitalTwinEntityMapper2 {
    /**
     * 保存孪生体实体
     *
     * @param digitalTwinEntity
     */
    void save(DigitalTwinEntity digitalTwinEntity);
}
