package com.zb.kl.kldtskeleton.skeleton;

import com.zb.kl.kldtmetadata.metadata.annotations.*;

@KLPropertyDefinitions(properties = {
        @KLPropertyDefinition(code = "PROP_KnowledgeItem", name = "知识条目", description = "知识条目", dataType = "ASPECT", aspectType = "数据模型", extraInfos = {"isBuiltIn:true"}),
})
@KLPropertyBindings(properties = {
        @KLPropertyBinding(name = "PROP_KnowledgeItem", aspectId = "KnowledgeItemAspectModel", description = "知识条目", extraInfos = {"isBuiltIn:true"})
})
@KLDigitalTwin(code = "KnowledgeItem", name = "知识条目", description = "知识条目")
public class KnowledgeItem extends DigitalTwin {

    @KLServiceDefinition(code = "getContent", name = "获取知识条目的内容", description = "获取知识条目的内容")
    @KLServiceResult(code = "result", name = "获取知识条目的内容", description = "获取知识条目的内容", dataType = "STRING")
    public String getContent() throws Exception {
        return "";
    }

}
