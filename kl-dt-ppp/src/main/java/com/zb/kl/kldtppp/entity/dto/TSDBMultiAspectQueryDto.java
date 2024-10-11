package com.zb.kl.kldtppp.entity.dto;

import com.zb.kl.kldtmetadata.metadata.PropertyDefinition;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.util.Map;

/**
 * @date 2024/8/27 17:41
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@EqualsAndHashCode(callSuper = true)
@Data
public class TSDBMultiAspectQueryDto extends TSDBCommonQueryDto {
    @Serial
    private static final long serialVersionUID = -3143467963626108989L;

    /*
     * 实体属性名称-数字模型字段定义集
     */
    private Map<String, Map<String, PropertyDefinition>> propCodesAapectFieldsMap;
}
