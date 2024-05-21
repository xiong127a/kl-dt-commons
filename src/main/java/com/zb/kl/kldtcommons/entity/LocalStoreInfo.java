package com.zb.kl.kldtcommons.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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
public class LocalStoreInfo {
    private String entityId;

    private String digitalTwinPropertyName;

    private String digitalTwinName;

    private String abilityCenterCode;
}
