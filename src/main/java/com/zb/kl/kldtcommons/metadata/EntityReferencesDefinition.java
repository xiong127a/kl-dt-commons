package com.zb.kl.kldtcommons.metadata;

import java.util.List;

/**
 * 关系定义
 *
 * @author qianyue
 * @since 2024-03-12
 */
public class EntityReferencesDefinition {

    /**
     * 继承血缘，自上而下，有序排列
     */
    private List<String> lineages;

    /**
     * 关系集合
     */
    private List<RelationshipDefinition> references;
}
