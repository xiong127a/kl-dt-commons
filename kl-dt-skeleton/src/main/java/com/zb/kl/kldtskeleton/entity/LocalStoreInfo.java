package com.zb.kl.kldtskeleton.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;
import java.util.Objects;

/**
 * @date 2024/3/8 18:25
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class LocalStoreInfo implements Cloneable {
    private String serviceCode;

    private String entityCode;

    private String entityDataId;

    private String twinCode;

    private String abilityCode;

    private String sessionId;

    //网关回调地址,用于引擎执行完服务后向网关推送数据
    private String gatewayUrl;

    private Map<String, Object> extraInfo;

    public boolean isIntact() {

        return StringUtils.isNoneBlank(entityCode, twinCode, abilityCode);
    }

    public boolean isDigitalTwinInfoIntact() {
        return StringUtils.isNoneBlank(twinCode, abilityCode);
    }

    public boolean hasAbilityCode() {

        return StringUtils.isNoneBlank(twinCode, abilityCode);
    }

    public boolean hasEntityCode() {

        return StringUtils.isNoneBlank(twinCode, entityCode);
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
                && StringUtils.equals(twinCode, that.twinCode)
                && StringUtils.equals(abilityCode, that.abilityCode);

        assert !isSameEntity : "Entity data ID is lost control.";

        return isSameEntity;
    }

    @Override
    public int hashCode() {

        return Objects.hash(entityCode, twinCode, abilityCode);
    }

    @Override
    public LocalStoreInfo clone() throws CloneNotSupportedException {
        return (LocalStoreInfo) super.clone();
    }
}
