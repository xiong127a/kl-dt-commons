package com.zb.kl.kldtskeleton.skeleton;

import com.zb.kl.kldtmetadata.metadata.AspectDefinition;
import com.zb.kl.kldtmetadata.metadata.BaseModelDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.*;
import lombok.extern.slf4j.Slf4j;

@KLPropertyDefinitions(properties = {
        @KLPropertyDefinition(code = "PROP_KnowledgeItem", name = "知识条目", description = "知识条目", dataType = "ASPECT", aspectType = "数据模型", extraInfos = {"isBuiltIn:true"}),
})
@KLPropertyBindings(properties = {
        @KLPropertyBinding(name = "PROP_KnowledgeItem", aspectId = "KnowledgeItemAspectModel", description = "知识条目", extraInfos = {"isBuiltIn:true"})
})

@Slf4j
@KLDigitalTwin(code = "KnowledgeItem", name = "知识条目", description = "知识条目")
public class KnowledgeItem extends DigitalTwin {

//    @Override
//    public void initializeEntity() throws Exception {
//        super.initializeEntity();
//        propertyBindingDefinitionMap.forEach((propertyCode, bindingDocument) -> {
//            if("KnowledgeItemAspectModel".equals(bindingDocument.getAspectId())){
//                String id = bindingDocument.getAspectId();
//                BaseModelDefinition aspectDefinition = getAspectDefinitionMap(id);
//                if (null == aspectDefinition) {
//                    log.warn("无法找到本体[{}]属性[{}]绑定的模型定义", getCode(), id);
//                    return;
//                }
//                try {
//                    KnowledgeItemAspectModel aspectModel = (KnowledgeItemAspectModel) KnowledgeItemAspectModel.fromDocument((AspectDefinition)aspectDefinition);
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

    @KLServiceDefinition(code = "getContent", name = "获取知识条目的内容", description = "获取知识条目的内容")
    @KLServiceResult(code = "result", name = "获取知识条目的内容", description = "获取知识条目的内容", dataType = "STRING")
    public String getContent() throws Exception {
        return "";
    }

}
