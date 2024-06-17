package com.zb.kl.kldtcommons.utils;

import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtcommons.entity.LocalStoreInfo;
import com.zb.kl.kldtcommons.skeleton.DigitalTwin;
import com.zb.kl.kldtcommons.types.DataSet;
import com.zb.kl.kldtcommons.types.collections.KVCollection;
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


    public DigitalEntityReserver(LocalStoreInfo newStoreInfo) {
        this.origin = ThreadLocalUtil.getLocalStoreInfo();
        ThreadLocalUtil.setLocalStoreInfo(newStoreInfo);
    }

    public DigitalEntityReserver(DigitalTwin digitalTwin) {

        this.origin = ThreadLocalUtil.getLocalStoreInfo();
        assert (StringUtils.equals(origin.getAbilityCenterCode(), digitalTwin.getAbilityCenterCode())) : "Ability center code lose control.";

        String originTwinCode = origin.getTwinCode();

        String newTwinCode = digitalTwin.getName();

        //TODO: can reference self???
        if (!StringUtils.equals(newTwinCode, originTwinCode)) {

            try {
                DataSet dataSet = DigitalTwin.getRelationEntityCode(origin.getAbilityCenterCode(), originTwinCode, origin.getEntityId(), newTwinCode);
                KVCollection firstRow = dataSet.getFirstRow();
                if (null != firstRow) {

                    LocalStoreInfo.LocalStoreInfoBuilder storeInfoBuilder = LocalStoreInfo.builder()
                            .abilityCenterCode(origin.getAbilityCenterCode())
                            .twinCode(newTwinCode);

                    String entityCode = firstRow.getStringValue("entityCode");
                    if (StringUtils.isNotBlank(entityCode)) {
                        storeInfoBuilder.entityId(entityCode);

                        String entityDataId = RedisUtil.getValue(Constant.RELATION_ENTITY_MAPPING_PRE + entityCode);
                        if (StringUtils.isNotBlank(entityDataId)) {
                            storeInfoBuilder.entityDataId(entityDataId);

                            ThreadLocalUtil.setLocalStoreInfo(storeInfoBuilder.build());

                            return;
                        } else {
                            //Not obtained entityCode mapping dataId
                            log.error("Get twinCode [{}] relation entity code error ! Please set relate entity code first.", newTwinCode);

                            throw new RuntimeException(String.format("Get twinCode [%s] relation entity code error ! Please set relate entity code first.", newTwinCode));
                        }
                    }

                }

                //Not obtained relate twin code
                log.error("Get twinCode [{}] relation entity code error ! Please set relate entity code first.", newTwinCode);

                throw new RuntimeException(String.format("Get twinCode [%s] relation entity code error ! Please set relate entity code first.", newTwinCode));

            } catch (Exception e) {
                log.error("Get twinCode [{}] relation entity code error ! Please set relate entity code first.", newTwinCode, e);

                throw new RuntimeException(String.format("Get twinCode [%s] relation entity code error ! Please set relate entity code first.", newTwinCode), e);
            }
        }
    }

    @Override
    public void close() throws IOException {
        ThreadLocalUtil.setLocalStoreInfo(origin);
    }
}
