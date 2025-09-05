package com.zb.kl.kldtskeleton.skeleton;

import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtmetadata.metadata.annotations.*;
import com.zb.kl.kldtmetadata.types.*;


@KLPropertyDefinitions(properties = {
        @KLPropertyDefinition(code = "PROP_KnowledgeChunkItem", name = "知识分块条目", description = "知识分块条目", dataType = "ASPECT", aspectType = "数据模型", extraInfos = {"isBuiltIn:true"}),
})
@KLPropertyBindings(properties = {
        @KLPropertyBinding(name = "PROP_KnowledgeChunkItem", aspectId = "KnowledgeItemAspectModel", description = "知识分块条目", extraInfos = {"isBuiltIn:true"})
})
@KLRelationDefinitions(relations = {
        @KLRelationDefinition(id = "REF_KnowledgeChunkItem", code = "REF_KnowledgeChunkItem", name = "属于", description = "实体属于某个组织", linkType = LinkType.O2M,
                modelId = "KnowledgeItem", modelCode = "KnowledgeItem", modelName = "知识条目", modelType = ModelType.DigitalTwin,
                memberName = "本体属于某个组织", memberType = MemberType.Relation, relationshipType = RelationshipType.ASSOCIATION, sourceCode = "KnowledgeChunkItem", sourceType = OriginType.Builtin)
})
@KLDigitalTwin(code = "KnowledgeChunkItem", name = "知识分块条目", description = "知识分块条目")
public class KnowledgeChunkItem extends KnowledgeItem {

    public void test() throws Exception {
        DataSet dataSet = this.getRelationEntityCode("REF_KnowledgeChunkItem", "KnowledgeFullTextItem", false, false);


    }
}
