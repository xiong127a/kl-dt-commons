package com.zb.kl.kldtskeleton.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Lists;
import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtcommons.common.exceptions.CommonException;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtskeleton.entity.AssociationEntity;
import com.zb.kl.kldtskeleton.entity.LocalStoreInfo;
import com.zb.kl.kldtskeleton.skeleton.DigitalTwin;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.Closeable;
import java.io.IOException;
import java.util.List;

/**
 * @date 2024/5/24 15:34
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Data
@Slf4j
public class DigitalEntityReserver implements Closeable {
    private final LocalStoreInfo origin;
    private LocalStoreInfo current;

    public DigitalEntityReserver(LocalStoreInfo newStoreInfo) {
        this.origin = ThreadLocalUtil.getLocalStoreInfo();
        ThreadLocalUtil.setLocalStoreInfo(newStoreInfo);
        this.current = newStoreInfo;
    }

    public DigitalEntityReserver(DigitalTwin digitalTwin, String relationCode, String serviceCode, KVCollection values) {

        this.origin = ThreadLocalUtil.getLocalStoreInfo();
        // 实体跨能力中心可以调用
//        assert (StringUtils.equals(origin.getAbilityCode(), digitalTwin.getAbilityCode())) : "Ability center code lose control.";

        String originTwinCode = origin.getTwinCode();

        String newTwinCode = digitalTwin.getCode();

        //TODO: can reference self??? 孪生体能跟自己建立关系吗
        if (!StringUtils.equals(newTwinCode, originTwinCode)) {

            try {
                if (null == relationCode) {
                    log.error("RelationCode cannot be blank. OriginTwinCode [{}] newTwinCode [{}]. Please check code.", originTwinCode, newTwinCode);

                    throw CommonException.error(String.format("RelationCode cannot be blank. OriginTwinCode [%s] newTwinCode [%s]. Please check code.", originTwinCode, newTwinCode));
                }

                DataSet dataSet = DigitalTwin.getRelationEntityCode(originTwinCode, Lists.newArrayList(relationCode), null, null, null, null);
                KVCollection firstRow = dataSet.getFirstRow();
                if (null != firstRow) {

                    LocalStoreInfo.LocalStoreInfoBuilder storeInfoBuilder = LocalStoreInfo.builder()
                            .abilityCode(origin.getAbilityCode())
                            .twinCode(newTwinCode);

                    Object relationEntitiesObj = firstRow.getValue("relationEntities");

                    if (null != relationEntitiesObj) {
                        List<AssociationEntity.RelatedEntity> relatedEntities = new ObjectMapper().convertValue(relationEntitiesObj, new TypeReference<>() {
                        });

                        //TODO 实体关联多个实体时未考虑
                        String relationEntityCode = relatedEntities.get(0).getRelationEntityCode();

                        storeInfoBuilder.entityCode(relationEntityCode);

                        IgniteCacheAble igniteCacheAble = SpringContextUtil.getBean(IgniteCacheAble.class);
                        String entityDataId = igniteCacheAble.getString(Constant.ENTITY_MAPPING_PRE + relationEntityCode);
                        if (StringUtils.isNotBlank(entityDataId)) {
                            storeInfoBuilder.entityDataId(entityDataId);

                            ThreadLocalUtil.setLocalStoreInfo(storeInfoBuilder.build());
                            this.current = storeInfoBuilder.build();

                            return;
                        } else {
                            String addTwinEntity = "addTwinEntity";
                            if (addTwinEntity.equals(serviceCode)) {
                                String entityDataIdFiled = "entityDataId";
                                entityDataId = values.getStringValue(entityDataIdFiled);

                                if (null != entityDataId) {
                                    storeInfoBuilder.entityDataId(entityDataId);

                                    ThreadLocalUtil.setLocalStoreInfo(storeInfoBuilder.build());
                                    this.current = storeInfoBuilder.build();

                                    return;
                                } else {
                                    //Not obtained entityCode mapping dataId
                                    log.error("Obtain twinCode [{}] relation entity code error ! Please set relate entity code first.", newTwinCode);

                                    throw new RuntimeException(String.format("Obtain twinCode [%s] relation entity code error ! Please set relate entity code first.", newTwinCode));
                                }
                            }

                            //Not obtained entityCode mapping dataId
                            log.error("Obtain twinCode [{}] relation entity code error ! Please set relate entity code first.", newTwinCode);

                            throw new RuntimeException(String.format("Obtain twinCode [%s] relation entity code error ! Please set relate entity code first.", newTwinCode));
                        }
                    }

                }

                //Not obtained relate twin code
                log.error("Obtain twinCode [{}] relation entity code error ! Please set relate entity code first.", newTwinCode);

                throw new RuntimeException(String.format("Obtain twinCode [%s] relation entity code error ! Please set relate entity code first.", newTwinCode));

            } catch (Exception e) {
                log.error("Obtain twinCode [{}] relation entity code error ! Please set relate entity code first.", newTwinCode, e);

                throw new RuntimeException(String.format("Obtain twinCode [%s] relation entity code error ! Please set relate entity code first.", newTwinCode), e);
            }
        }
    }

    @Override
    public void close() throws IOException {
        if(origin != null){
            ThreadLocalUtil.setLocalStoreInfo(origin);
        }else if(current != null){
            ThreadLocalUtil.setLocalStoreInfo(current);
        }
    }
}
