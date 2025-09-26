package com.zb.kl.kldtskeleton.skeleton;

import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtmetadata.metadata.AspectDefinition;
import com.zb.kl.kldtmetadata.metadata.BaseModelDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.*;
import com.zb.kl.kldtmetadata.types.*;
import lombok.extern.slf4j.Slf4j;


@KLPropertyDefinitions(properties = {
        @KLPropertyDefinition(code = "PROP_KnowledgeChunkItem", name = "知识分块条目", description = "知识分块条目", dataType = "ASPECT", aspectType = "数据模型", extraInfos = {"isBuiltIn:true"}),
})
@KLPropertyBindings(properties = {
        @KLPropertyBinding(name = "PROP_KnowledgeChunkItem", aspectId = "KnowledgeChunkItemAspectModel", description = "知识分块条目", extraInfos = {"isBuiltIn:true"})
})
@KLRelationDefinitions(relations = {
        @KLRelationDefinition(id = "REF_Chunk_Belong_FullText", code = "REF_Chunk_Belong_FullText", name = "属于", description = "分块属于哪个原文", linkType = LinkType.M2O,
                modelId = "KnowledgeFullTextItem", modelCode = "KnowledgeFullTextItem", modelName = "知识条目", modelType = ModelType.DigitalTwin,
                memberName = "分块属于哪个原文", memberType = MemberType.Relation, relationshipType = RelationshipType.ASSOCIATION, sourceCode = "KnowledgeChunkItem", sourceType = OriginType.Builtin),
        @KLRelationDefinition(id = "REF_Chunk_Belong_Section", code = "REF_Chunk_Belong_Section", name = "包含", description = "分块属于哪个分段", linkType = LinkType.M2O,
                modelId = "KnowledgeSectionItem", modelCode = "KnowledgeSectionItem", modelName = "知识分块条目", modelType = ModelType.DigitalTwin,
                memberName = "分段条目包含哪些分段条目", memberType = MemberType.Relation, relationshipType = RelationshipType.ASSOCIATION, sourceCode = "KnowledgeChunkItem", sourceType = OriginType.Builtin),
})

@Slf4j
@KLDigitalTwin(code = "KnowledgeChunkItem", name = "知识分块条目", description = "知识分块条目")
public class KnowledgeChunkItem extends KnowledgeItem {

//    @Override
//    public void initializeEntity() throws Exception {
//        super.initializeEntity();
//        propertyBindingDefinitionMap.forEach((propertyCode, bindingDocument) -> {
//            if("KnowledgeFullTextItemAspectModel".equals(bindingDocument.getAspectId())){
//                String id = bindingDocument.getAspectId();
//                BaseModelDefinition aspectDefinition = getAspectDefinitionMap(id);
//                if (null == aspectDefinition) {
//                    log.warn("无法找到本体[{}]属性[{}]绑定的模型定义", getCode(), id);
//                    return;
//                }
//                try {
//                    KnowledgeChunkItemAspectModel aspectModel = (KnowledgeChunkItemAspectModel) KnowledgeChunkItemAspectModel.fromDocument((AspectDefinition)aspectDefinition);
//                    aspectModel.setCategory(aspectDefinition.getCategory());
//                    aspectModel.setDigitalTwin(this);
//                    aspectModel.setDigitalTwinPropertyId(bindingDocument.getId());
//                    aspectModel.setDigitalTwinPropertyName(propertyCode);
//                    aspectModel.initializeEntity();
//                    DigitalTwinProperty prop = new DigitalTwinProperty(getCode(), getPropertyDefinitions().get(propertyCode), bindingDocument, aspectModel);
//                    getPropertyCollection().put(propertyCode, prop);
//                    getPropName2AspectCollection().put(propertyCode, aspectModel);
//                } catch (Exception e) {
//                    throw new RuntimeException(e);
//                }
//            }
//        });
//    }
}
