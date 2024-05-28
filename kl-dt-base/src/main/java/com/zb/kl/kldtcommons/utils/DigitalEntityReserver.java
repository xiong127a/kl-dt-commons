package com.zb.kl.kldtcommons.utils;

import com.zb.kl.kldtcommons.entity.LocalStoreInfo;
import com.zb.kl.kldtcommons.skeleton.DigitalTwin;
import com.zb.kl.kldtcommons.types.DataSet;
import com.zb.kl.kldtcommons.types.collections.KVCollection;
import lombok.extern.slf4j.Slf4j;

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

    public DigitalEntityReserver(LocalStoreInfo newStoreInfo, DigitalTwin digitalTwin) {
        this.origin = ThreadLocalUtil.getLocalStoreInfo();

        String digitalTwinName = origin.getDigitalTwinName();

        String newTwinName;
        if (!digitalTwinName.equals(newTwinName = newStoreInfo.getDigitalTwinName())) {
            try {
                DataSet dataSet = digitalTwin.getRelationEntityCode(newTwinName);

                KVCollection firstRow = dataSet.getFirstRow();
                if (null != firstRow) {
                    String entityCode = firstRow.getStringValue("entityCode");

                    newStoreInfo.setEntityId(entityCode);

                    ThreadLocalUtil.setLocalStoreInfo(newStoreInfo);
                }
            } catch (Exception e) {
                log.error("Get twinCode [{}] relation entity code error ! Please set relate entity code first.", newTwinName, e);

                throw new RuntimeException(String.format("Get twinCode [%s] relation entity code error ! Please set relate entity code first.", newTwinName), e);
            }
        }
    }

    @Override
    public void close() throws IOException {
        ThreadLocalUtil.setLocalStoreInfo(origin);
    }
}
