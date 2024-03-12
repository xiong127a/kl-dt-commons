package com.zb.kl.kldtcommons.persistence;

/**
 * @date 2024/3/5 17:55
 * @author chenghuikang
 * @version 1.0
 * @description 孪生体id与孪生体实体id持久化接口
 **/
public interface DigitalTwinEntityPersistence {

    /**
     * 将孪生体id与孪生体实体id关系保存到数据库中
     *
     * @param twinId
     * @param twinEntityId
     */
    void save(String twinId,String twinEntityId);
}
