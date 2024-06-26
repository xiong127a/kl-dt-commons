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

    private String entityCode;

    private String entityDataId;

    private String twinCode;

    private String abilityCode;

    public boolean isIntact() {

        return StringUtils.isNoneBlank(entityCode, entityDataId, twinCode, abilityCode);
    }

    public boolean isDigitalTwinInfoIntact() {
        return StringUtils.isNoneBlank(twinCode, abilityCode);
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
        boolean isSameEntity = StringUtils.equals(entityCode, that.entityCode)
                //&& StringUtils.equals(entityDataId, that.entityDataId)
                && StringUtils.equals(twinCode, that.twinCode)
                && StringUtils.equals(abilityCode, that.abilityCode);

        if (isSameEntity) {
            assert (StringUtils.equals(entityDataId, that.entityDataId)) : "Entity data ID is lost control.";
        }

        return isSameEntity;
    }

    @Override
    public int hashCode() {

        return Objects.hash(entityCode, entityDataId, twinCode, abilityCode);
    }

    @Override
    public LocalStoreInfo clone() throws CloneNotSupportedException {
        return LocalStoreInfo.builder()
                .abilityCode(abilityCode)
                .twinCode(twinCode)
                .entityDataId(entityDataId)
                .entityCode(entityCode)
                .build();
    }
}
