package com.zb.kl.kldtskeleton.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntityAlias;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @date 2024/11/26 16:07
 * @author wyt
 * @version 1.0
 * @description 孪生体实体别名持久化接口
 **/

@DS("igniteBuilder")
public interface DigitalTwinEntityAliasMapper extends BaseMapper<DigitalTwinEntityAlias> {
    /**
     * 保存孪生体实体别名
     * @param alias
     */
    void save(DigitalTwinEntityAlias alias);

    /**
     * 更新孪生体实体别名
     * @param alias
     */
    void update(DigitalTwinEntityAlias alias);

    /**
     * 获取实体别名列表
     * @param entityId
     * @return
     */
    List<DigitalTwinEntityAlias> getEntityAliasList(String entityId);

    DigitalTwinEntityAlias getById(String id);

    long getByAlias(String alias);

    long entityByAlias(String alias);

    List<DigitalTwinEntityAlias> getListByAliasName(String alias);

    void updateEntityName(@Param("entityName") String entityName, @Param("entityId") String entityId);

    void deleteByEntityId(String entityId);

    List<DigitalTwinEntityAlias> listByCode(String entityCode);

    List<DigitalTwinEntityAlias> listByEntityId(@Param("entityIdList") List<String> entityIdList);

}
