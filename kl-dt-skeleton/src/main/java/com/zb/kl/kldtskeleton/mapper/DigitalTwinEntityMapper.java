package com.zb.kl.kldtskeleton.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntity;
import com.zb.kl.kldtcommons.entity.TwinEntityQuery;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @date 2024/3/5 17:55
 * @author chenghuikang
 * @version 1.0
 * @description 孪生体实体持久化接口
 **/

@DS("igniteBuilder")
public interface DigitalTwinEntityMapper extends BaseMapper<DigitalTwinEntity> {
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
     * 根据实体code获取实体对象定义
     * @param entityCode
     * @return
     */
    DigitalTwinEntity queryEntityByCode(String entityCode);

    /**
     * 检索所有孪生体实体
     * @return
     */
    List<DigitalTwinEntity> listDigitalSystemEntities();

    /**
     * 检索所有孪生体实体
     * @return
     */
    List<DigitalTwinEntity> listTwinEntitiesByTwinCode(@Param("twinCode") String twinCode);

    void deleteById(String id);

    void deleteByEntityNameAndTwinName(@Param("abilityCode") String abilityCode, @Param("twinName") String twinName, @Param("entityName") String entityName);

    List<DigitalTwinEntity> page(@Param("twinEntity") DigitalTwinEntity twinEntity, @Param("limitCount") Long limitCount, @Param("pageSize") Long pageSize);

    List<DigitalTwinEntity> getDigitalTwinEntityList(@Param("twinEntity") TwinEntityQuery twinEntity);

    DigitalTwinEntity getById(@Param("id") String id);

    long total(@Param("twinEntity") DigitalTwinEntity twinEntity);

    Long countTwinEntity(@Param("arrangeTwinIdList") List<String> arrangeTwinIdList);

    List<DigitalTwinEntity> getTwinEntityByTwinCodeAndAbilityCode(@Param("twinCode") String twinCode, @Param("abilityCode") String abilityCode);

    List<DigitalTwinEntity> getTwinEntityByEntityType(@Param("abilityCode") String abilityCode, @Param("entityType") Integer entityType, @Param("queryParam") String queryParam);

    Long countTwinEntityByRelation(@Param("idList") List<String> idList);

    void deleteTwinEntityById(@Param("idList") List<String> idList);

    Long countByCode(@Param("entityCode") String entityCode);

    List<DigitalTwinEntity> getAbilityAllEntity(@Param("entityCode") String entityCode);

    /**
     * 根据实体code精确查询所有实体
     *
     * @param startTime
     * @param endTime
     * @param entityName
     * @return
     */
    List<DigitalTwinEntity> getAllEntityByTimeAndEntityName(@Param("startTime") String startTime, @Param("endTime") String endTime, @Param("entityName") String entityName);

    /**
     * 根据实体code模糊查询所有实体
     *
     * @param startTime
     * @param endTime
     * @param entityName
     * @return
     */
    List<DigitalTwinEntity> getEntityListByTimeAndEntityNameFuzzy(@Param("startTime") String startTime, @Param("endTime") String endTime, @Param("entityName") String entityName);

    Long countByName(@Param("entityName") String entityName);

    List<DigitalTwinEntity> getAllElementTwin(Integer entityType);

    Long countEntityByAbilityCode(String abilityCode);



    List<DigitalTwinEntity> listTwinEntitiesByEntityCodes(@Param("entitySet") List<String> entitySet);

    List<DigitalTwinEntity> getEntityByTwinCodes(@Param("twinCodeList") List<String> twinCodeList, @Param("entityType") Integer entityType);

    List<DigitalTwinEntity> entityRelationPage(@Param("twinEntity") DigitalTwinEntity twinEntity, @Param("limitCount") Long limitCount, @Param("pageSize") Long pageSize, @Param("entityCodeList") List<String> entityCodeList);
    Long entityRelationCount(@Param("twinEntity") DigitalTwinEntity twinEntity, @Param("entityCodeList") List<String> entityCodeList);

    List<DigitalTwinEntity> getTwinEntityRelationByEntityType(@Param("entityCodeList") List<String> entityCodeList, @Param("entityType") Integer entityType, @Param("queryParam") String queryParam);

    List<DigitalTwinEntity> entityByOrganization(@Param("abilityCode") String abilityCode, @Param("orgIds") List<String> orgIds);
    List<DigitalTwinEntity> entityByIdList(@Param("entityIdList") List<String> entityIdList, @Param("userId") String userId);

    List<DigitalTwinEntity> getEntityByAbilityCode(@Param("abilityCode") String abilityCode);

    List<DigitalTwinEntity> listTwinEntities(@Param("abilityCode") String abilityCode,@Param("entityName") String entityName);

    List<DigitalTwinEntity> queryEntityByCodeList(@Param("entityCode") String entityCode, @Param("abilityCode") String abilityCode);

    List<String> getEntityTwinCode(@Param("twinEntity") TwinEntityQuery twinEntity);
    Long countByNameUserId(@Param("entityName") String entityName, @Param("userId") String userId, @Param("twinCode") String twinCode);


    List<DigitalTwinEntity> getParentEntityCodeByEntityCodeAndAbilityCode(@Param("entityCode") String entityCode, @Param("abilityCode") String abilityCode,@Param("entityType") Integer entityType);

    Long organizationExistEntity(@Param("abilityCode") String abilityCode, @Param("organizationId") String organizationId);

    /**
     * 根据实体code查询父级组织实体
     * @param entityCode
     * @return
     */
    DigitalTwinEntity getEntityByAbilityCodeAndEntityCode(@Param("abilityCode") String abilityCode, @Param("entityCode") String entityCode);

    /**
     * 根据实体code查询父级组织实体
     * @param entityCode
     * @return
     */
    DigitalTwinEntity getParentOrganizationEntity(@Param("abilityCode") String abilityCode, @Param("entityCode") String entityCode);


    List<DigitalTwinEntity> getEntityListByTwinCodeEntityNameTime(@Param("startTime") String startTime, @Param("endTime") String endTime, @Param("keyWordList") List<String> keyWordList, @Param("twinCodeList") List<String> twinCodeList);

    List<DigitalTwinEntity> orgNameCheck(@Param("abilityCode") String abilityCode, @Param("entityName") String entityName, @Param("entityType") Integer entityType);

    List<DigitalTwinEntity> dimEntityName(@Param("entityName") String entityName, @Param("pageNo") Long pageNo, @Param("pageSize") Long pageSize);

    /**
     * 将所有实体保存到manticore
     * @param abilityCode
     */
    List<DigitalTwinEntity> getAllElementEntity(@Param("abilityCode") String abilityCode);

}
