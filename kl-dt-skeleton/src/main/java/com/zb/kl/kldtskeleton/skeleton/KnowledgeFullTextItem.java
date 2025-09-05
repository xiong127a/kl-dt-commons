package com.zb.kl.kldtskeleton.skeleton;


import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtmetadata.metadata.annotations.*;
import com.zb.kl.kldtmetadata.types.*;
import com.zb.kl.kldtskeleton.managers.DigitalTwinManager;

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
        @KLRelationDefinition(id = "REF_KnowledgeFullTextItem", code = "REF_KnowledgeFullTextItem", name = "属于", description = "全文條目属于哪個分快條目", linkType = LinkType.O2M,
                modelId = "KnowledgeChunkItem", modelCode = "KnowledgeChunkItem", modelName = "知识分块条目", modelType = ModelType.DigitalTwin,
                memberName = "全文條目属于哪個分快條目", memberType = MemberType.Relation, relationshipType = RelationshipType.ASSOCIATION, sourceCode = "KnowledgeFullTextItem", sourceType = OriginType.Builtin)
})

@KLDigitalTwin(code = "KnowledgeFullTextItem", name = "知识全文条目", description = "知识全文条目")
public class KnowledgeFullTextItem extends KnowledgeItem {


    public void getKnowledgeChunkItem() throws Exception {
        DataSet dataSet = this.getRelationEntityCode("REF_KnowledgeFullTextItem", "KnowledgeChunkItem", false, false);
        dataSet.getData().getFirstRow().get("relationEntities");

        String relationTwinCode = "";
        DigitalTwin digitalTwin = DigitalTwinManager.getInstance().getEntity(relationTwinCode);
        Map<String, DigitalTwinProperty> propertyCollection = digitalTwin.getPropertyCollection();
        DigitalTwinProperty property = propertyCollection.get("PROP_KnowledgeFullTextItem");
        BaseAspectModel model = property.getAspectModel();
    }
}
