package com.zb.kl.kldtskeleton.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @date 2024/7/22 15:12
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class AssociationEntity implements Serializable {
    /**
     * 孪生体关系code
     */
    private String relationCode;

    /**
     * 当前孪生体能力中心code
     */
    private String abilityCode;

    /**
     * 当前孪生体code
     */
    private String twinCode;

    /**
     * 当前实体code
     */
    private String entityCode;

    /**
     * 关联孪生体code
     */
    private String relationTwinCode;

    /**
     * 关联实体code
     */
    private String relationEntityCode;
}
