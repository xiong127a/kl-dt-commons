package com.zb.kl.kldtskeleton.mapper;

import com.zb.kl.kldtcommons.entity.DigitalTwinEntity;

import java.util.List;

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

    /**
     * 更新孪生体实体
     *
     * @param digitalTwinEntity
     */
    void update(DigitalTwinEntity digitalTwinEntity);

    /**
     * 根据孪生体初始化脚本生成的孪生体实体id获取数字系统中源孪生体实体id
     * @param digitalTwinEntityId
     * @return
     */
    String getDigitalSystemEntityId(String digitalTwinEntityId);

    /**
     * 根据实体code获取实体对象定义
     * @param entityCode
     * @return
     */
    DigitalTwinEntity queryEntityByCode(String entityCode);

    /**
     * 检索所有孪生体实体
     * @return
     */
    List<DigitalTwinEntity> listDigitalSystemEntitys();
}
