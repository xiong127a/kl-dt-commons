package com.zb.kl.kldtskeleton.entity;

import com.zb.kl.kldtmetadata.types.LinkType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @date 2024/7/22 15:12
 * @author chenghuikang
 * @version 1.0
 * @description 实体关系
 **/

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class AssociationEntity implements Serializable {
    @Serial
    private static final long serialVersionUID = -8577105383175594031L;
    /**
     * 关系code
     */
    private String relationCode;
    /**
     * 关系名称
     */
    private String relationName;
    private String abilityCode;
    /**
     * 当前孪生体code
     */
    private String twinCode;

    private String twinId;
    /**
     * 当前实体code
     */
    private String entityCode;
    private String entityName;
    /**
     * 关联孪生体能力中心code
     */
    private String relationAbilityCode;
    /**
     * 关联孪生体code
     */
    private String relationTwinCode;

    /**
     * 连接类型（1-1、1-M、M-1、M-M）
     */
    private LinkType linkType;

    private List<RelatedEntity> relatedEntities;

    /**
     *
     */
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    @Data
    public static class RelatedEntity {

        private String relationEntityId;
        /**
         * 关联实体code
         */
        private String relationEntityCode;
        /**
         * 关联实体名称
         */
        private String relationEntityName;

        private String relationTwinId;
        private String relationTwinCode;

        private boolean isNextStep = false;
    }
}




