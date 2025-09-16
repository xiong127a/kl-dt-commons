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
        @KLRelationDefinition(id = Constant.REF_entity_belong_org, code = Constant.REF_entity_belong_org, name = "属于", description = "实体属于某个组织", linkType = LinkType.O2M,
                modelId = "KnowledgeChunkItem", modelCode = "KnowledgeChunkItem", modelName = "知识分块条目", modelType = ModelType.DigitalTwin,
                memberName = "本体属于某个组织", memberType = MemberType.Relation, relationshipType = RelationshipType.ASSOCIATION, sourceCode = "KnowledgeSectionItem", sourceType = OriginType.Builtin),
        @KLRelationDefinition(id = Constant.REF_entity_belong_org, code = Constant.REF_entity_belong_org, name = "属于", description = "实体属于某个组织", linkType = LinkType.O2O,
                modelId = "KnowledgeFullTextItem", modelCode = "KnowledgeFullTextItem", modelName = "知识全文条目", modelType = ModelType.DigitalTwin,
                memberName = "本体属于某个组织", memberType = MemberType.Relation, relationshipType = RelationshipType.ASSOCIATION, sourceCode = "KnowledgeSectionItem", sourceType = OriginType.Builtin)
})
@Slf4j
@KLDigitalTwin(code = "KnowledgeSectionItem", name = "知识分段条目", description = "知识分段条目")
public class KnowledgeSectionItem extends KnowledgeItem {

    @Override
    public void initializeEntity() throws Exception {
        super.initializeEntity();
        propertyBindingDefinitionMap.forEach((propertyCode, bindingDocument) -> {
            if("KnowledgeFullTextItemAspectModel".equals(bindingDocument.getAspectId())){
                String id = bindingDocument.getAspectId();
                BaseModelDefinition aspectDefinition = getAspectDefinitionMap(id);
                if (null == aspectDefinition) {
                    log.warn("无法找到本体[{}]属性[{}]绑定的模型定义", getCode(), id);
                    return;
                }
                try {
                    KnowledgeSectionItemAspectModel aspectModel = (KnowledgeSectionItemAspectModel) KnowledgeSectionItemAspectModel.fromDocument((AspectDefinition)aspectDefinition);
                    aspectModel.setCategory(aspectDefinition.getCategory());
                    aspectModel.setDigitalTwin(this);
                    aspectModel.setDigitalTwinPropertyId(bindingDocument.getId());
                    aspectModel.setDigitalTwinPropertyName(propertyCode);
                    aspectModel.initializeEntity();
                    DigitalTwinProperty prop = new DigitalTwinProperty(getCode(), getPropertyDefinitions().get(propertyCode), bindingDocument, aspectModel);
                    getPropertyCollection().put(propertyCode, prop);
                    getPropName2AspectCollection().put(propertyCode, aspectModel);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        });
    }
}
