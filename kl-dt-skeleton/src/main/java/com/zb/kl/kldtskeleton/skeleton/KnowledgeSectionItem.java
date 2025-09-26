package com.zb.kl.kldtskeleton.skeleton;


import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtmetadata.metadata.AspectDefinition;
import com.zb.kl.kldtmetadata.metadata.BaseModelDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.*;
import com.zb.kl.kldtmetadata.types.*;
import lombok.extern.slf4j.Slf4j;

@KLPropertyDefinitions(properties = {
        @KLPropertyDefinition(code = "PROP_KnowledgeSectionItem", name = "知识分段条目", description = "知识分段条目", dataType = "ASPECT", aspectType = "数据模型", extraInfos = {"isBuiltIn:true"}),
})
@KLPropertyBindings(properties = {
        @KLPropertyBinding(name = "PROP_KnowledgeSectionItem", aspectId = "KnowledgeSectionItemAspectModel", description = "知识分段条目", extraInfos = {"isBuiltIn:true"})
})
@KLRelationDefinitions(relations = {
        @KLRelationDefinition(id = "REF_Section_Contain_Chunk", code = "REF_Section_Contain_Chunk", name = "包含", description = "分段条目属于哪个分块条目", linkType = LinkType.O2M,
                modelId = "KnowledgeChunkItem", modelCode = "KnowledgeChunkItem", modelName = "知识分段条目", modelType = ModelType.DigitalTwin,
                memberName = "全文条目包含哪些分段条目", memberType = MemberType.Relation, relationshipType = RelationshipType.ASSOCIATION, sourceCode = "KnowledgeSectionItem", sourceType = OriginType.Builtin),
        @KLRelationDefinition(id = "REF_Section_Belong_FullText", code = "REF_Section_Belong_FullText", name = "属于", description = "分段属于哪个原文", linkType = LinkType.M2O,
                modelId = "KnowledgeFullTextItem", modelCode = "KnowledgeFullTextItem", modelName = "知识条目", modelType = ModelType.DigitalTwin,
                memberName = "分段属于哪个原文", memberType = MemberType.Relation, relationshipType = RelationshipType.ASSOCIATION, sourceCode = "KnowledgeSectionItem", sourceType = OriginType.Builtin)
})
@Slf4j
@KLDigitalTwin(code = "KnowledgeSectionItem", name = "知识分段条目", description = "知识分段条目")
public class KnowledgeSectionItem extends KnowledgeItem {

}
