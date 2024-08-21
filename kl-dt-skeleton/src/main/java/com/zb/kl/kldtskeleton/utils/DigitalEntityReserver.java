package com.zb.kl.kldtskeleton.utils;

import com.google.common.collect.Lists;
import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtcommons.common.exceptions.CommonException;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtskeleton.entity.LocalStoreInfo;
import com.zb.kl.kldtskeleton.skeleton.DigitalTwin;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.Closeable;
import java.io.IOException;

/**
 * @date 2024/5/24 15:34
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Slf4j
public class DigitalEntityReserver implements Closeable {
    private final LocalStoreInfo origin;

    private final IgniteCacheAble igniteCacheAble = SpringContextUtil.getBean(IgniteCacheAble.class);


    public DigitalEntityReserver(LocalStoreInfo newStoreInfo) {
        this.origin = ThreadLocalUtil.getLocalStoreInfo();
        ThreadLocalUtil.setLocalStoreInfo(newStoreInfo);
    }

    public DigitalEntityReserver(DigitalTwin digitalTwin, String relationCode, String serviceCode, KVCollection values) {

        this.origin = ThreadLocalUtil.getLocalStoreInfo();
        assert (StringUtils.equals(origin.getAbilityCode(), abilityCode)) : "Ability center code lose control.";

        String originTwinCode = origin.getTwinCode();

        //TODO: can reference self???
        if (!StringUtils.equals(twinCode, originTwinCode)) {

            try {
                if (null == relationCode) {
                    log.error("RelationCode cannot be blank. OriginTwinCode [{}] newTwinCode [{}]. Please check code.", originTwinCode, twinCode);

                    throw CommonException.error(String.format("RelationCode cannot be blank. OriginTwinCode [%s] newTwinCode [%s]. Please check code.", originTwinCode, twinCode));
                }

                DataSet dataSet = DigitalTwin.getRelationEntityCode(origin.getAbilityCode(), originTwinCode, Lists.newArrayList(relationCode));
                KVCollection firstRow = dataSet.getFirstRow();
                if (null != firstRow) {

                    LocalStoreInfo.LocalStoreInfoBuilder storeInfoBuilder = LocalStoreInfo.builder()
                            .abilityCode(origin.getAbilityCode())
                            .twinCode(twinCode);

                    String relationEntityCode = firstRow.getStringValue("relationEntityCode");
                    if (StringUtils.isNotBlank(relationEntityCode)) {
                        storeInfoBuilder.entityCode(relationEntityCode);

                        String entityDataId = igniteCacheAble.getString(Constant.RELATION_ENTITY_MAPPING_PRE + relationEntityCode);
                        if (StringUtils.isNotBlank(entityDataId)) {
                            storeInfoBuilder.entityDataId(entityDataId);

                            ThreadLocalUtil.setLocalStoreInfo(storeInfoBuilder.build());

                            return;
                        } else {
                            String addTwinEntity = "addTwinEntity";
                            if (addTwinEntity.equals(serviceCode)) {
                                String entityDataIdFiled = "entityDataId";
                                entityDataId = values.getStringValue(entityDataIdFiled);

                                if (null != entityDataId) {
                                    storeInfoBuilder.entityDataId(entityDataId);

                                    ThreadLocalUtil.setLocalStoreInfo(storeInfoBuilder.build());

                                    return;
                                } else {
                                    //Not obtained entityCode mapping dataId
                                    log.error("Obtain twinCode [{}] relation entity code error ! Please set relate entity code first.", newTwinCode);

                                    throw new RuntimeException(String.format("Obtain twinCode [%s] relation entity code error ! Please set relate entity code first.", newTwinCode));
                                }
                            }

                            //Not obtained entityCode mapping dataId
                            log.error("Obtain twinCode [{}] relation entity code error ! Please set relate entity code first.", twinCode);

                            throw new RuntimeException(String.format("Obtain twinCode [%s] relation entity code error ! Please set relate entity code first.", twinCode));
                        }
                    }

                }

                //Not obtained relate twin code
                log.error("Obtain twinCode [{}] relation entity code error ! Please set relate entity code first.", twinCode);

                throw new RuntimeException(String.format("Obtain twinCode [%s] relation entity code error ! Please set relate entity code first.", twinCode));

            } catch (Exception e) {
                log.error("Obtain twinCode [{}] relation entity code error ! Please set relate entity code first.", twinCode, e);

                throw new RuntimeException(String.format("Obtain twinCode [%s] relation entity code error ! Please set relate entity code first.", twinCode), e);
            }
        }
    }

    @Override
    public void close() throws IOException {
        ThreadLocalUtil.setLocalStoreInfo(origin);
    }
}
