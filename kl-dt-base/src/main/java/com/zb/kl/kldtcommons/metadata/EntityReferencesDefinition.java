package com.zb.kl.kldtcommons.metadata;

import com.zb.kl.kldtcommons.metadata.RelationshipDefinition;

import java.util.ArrayList;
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
    private List<String> lineages = new ArrayList<>();

    /**
     * 关系集合
     */
    private List<RelationshipDefinition> references = new ArrayList<>();

    public List<String> getLineages() {
        return lineages;
    }

    public void setLineages(List<String> lineages) {
        this.lineages = lineages;
    }

    public List<RelationshipDefinition> getReferences() {
        return references;
    }

    public void setReferences(List<RelationshipDefinition> references) {
        this.references = references;
    }
}
