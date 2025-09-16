package com.zb.kl.kldtskeleton.skeleton;


import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtmetadata.metadata.AspectDefinition;
import com.zb.kl.kldtmetadata.metadata.BaseModelDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.*;
import com.zb.kl.kldtmetadata.types.*;
import com.zb.kl.kldtskeleton.managers.DigitalTwinManager;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;


@KLPropertyDefinitions(properties = {
        @KLPropertyDefinition(code = "PROP_KnowledgeFullTextItem", name = "知识全文条目", description = "知识全文条目", dataType = "ASPECT", aspectType = "数据模型", extraInfos = {"isBuiltIn:true"}),
})
@KLPropertyBindings(properties = {
        @KLPropertyBinding(name = "PROP_KnowledgeFullTextItem", aspectId = "KnowledgeFullTextItemAspectModel", description = "知识全文条目", extraInfos = {"isBuiltIn:true"})
})
@KLRelationDefinitions(relations = {
        @KLRelationDefinition(id = Constant.REF_entity_belong_org, code = Constant.REF_entity_belong_org, name = "属于", description = "实体属于某个组织", linkType = LinkType.O2O,
                modelId = "FileRepository", modelCode = "FileRepository", modelName = "文档库", modelType = ModelType.DigitalTwin,
                memberName = "本体属于某个组织", memberType = MemberType.Relation, relationshipType = RelationshipType.ASSOCIATION, sourceCode = "KnowledgeFullTextItem", sourceType = OriginType.Builtin),
        @KLRelationDefinition(id = "REF_KnowledgeFullTextItem", code = "REF_KnowledgeFullTextItem", name = "属于", description = "全文条目属于哪个分快条目", linkType = LinkType.O2M,
                modelId = "KnowledgeChunkItem", modelCode = "KnowledgeChunkItem", modelName = "知识分块条目", modelType = ModelType.DigitalTwin,
                memberName = "全文条目属于哪个分快条目", memberType = MemberType.Relation, relationshipType = RelationshipType.ASSOCIATION, sourceCode = "KnowledgeFullTextItem", sourceType = OriginType.Builtin)
})

@Slf4j
@KLDigitalTwin(code = "KnowledgeFullTextItem", name = "知识全文条目", description = "知识全文条目")
public class KnowledgeFullTextItem extends KnowledgeItem {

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
//                    KnowledgeFullTextItemAspectModel aspectModel = (KnowledgeFullTextItemAspectModel) KnowledgeFullTextItemAspectModel.fromDocument((AspectDefinition)aspectDefinition);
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

    @KLServiceDefinition(code = "getKnowledgeChunkItem", name = "获取知识分块条目", description = "获取知识分块条目", category = CategoryType.KNOWLEDGEBASE)
    @KLServiceResult(code = "result", name = "知识分块条目", description = "知识分块条目", dataType = "DATASET")
    public void getKnowledgeChunkItem() throws Exception {
        DataSet dataSet = this.getRelationEntityCode("REF_KnowledgeFullTextItem", "KnowledgeChunkItem", false, false);
        dataSet.getData().getFirstRow().get("relationEntities");

        String relationTwinCode = "REF_KnowledgeFullTextItem";
        DigitalTwin digitalTwin = DigitalTwinManager.getInstance().getEntity(relationTwinCode);
        Map<String, DigitalTwinProperty> propertyCollection = digitalTwin.getPropertyCollection();
        DigitalTwinProperty property = propertyCollection.get("PROP_KnowledgeFullTextItem");
        BaseAspectModel model = property.getAspectModel();
    }
}
