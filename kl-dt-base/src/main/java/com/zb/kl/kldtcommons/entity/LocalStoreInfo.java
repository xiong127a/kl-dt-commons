package com.zb.kl.kldtcommons.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;

/**
 * @date 2024/3/8 18:25
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class LocalStoreInfo implements Cloneable{

    private String entityId;

    private String entityDataId;

    private String twinCode;

    private String abilityCenterCode;

    public boolean isIntact() {

        return StringUtils.isNoneBlank(entityId, entityDataId, twinCode, abilityCenterCode);
    }

    public boolean isDigitalTwinInfoIntact() {
        return StringUtils.isNoneBlank(twinCode, abilityCenterCode);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {

            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        LocalStoreInfo that = (LocalStoreInfo) o;
        boolean isSameEntity = StringUtils.equals(entityId, that.entityId)
                //&& StringUtils.equals(entityDataId, that.entityDataId)
                && StringUtils.equals(twinCode, that.twinCode)
                && StringUtils.equals(abilityCenterCode, that.abilityCenterCode);

        if (isSameEntity) {
            assert (StringUtils.equals(entityDataId, that.entityDataId)) : "Entity data ID is lost control.";
        }

        return isSameEntity;
    }

    @Override
    public int hashCode() {

        return Objects.hash(entityId, entityDataId, twinCode, abilityCenterCode);
    }

    @Override
    public LocalStoreInfo clone() throws CloneNotSupportedException {
        return LocalStoreInfo.builder()
                .abilityCenterCode(abilityCenterCode)
                .twinCode(twinCode)
                .entityDataId(entityDataId)
                .entityId(entityId)
                .build();
    }
}
