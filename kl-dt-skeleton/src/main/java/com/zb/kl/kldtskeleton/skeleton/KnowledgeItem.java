package com.zb.kl.kldtskeleton.skeleton;

import com.zb.kl.kldtmetadata.metadata.annotations.*;
import com.zb.kl.kldtmetadata.types.AspectType;
import com.zb.kl.kldtmetadata.types.CategoryType;
import com.zb.kl.kldtmetadata.types.OriginType;


//@KLPropertyDefinitions(properties = {
//    @KLPropertyDefinition(code = "PROP_KnowledgeItem", name = "知识条目", description = "知识条目", dataType = "ASPECT", aspectType = "数据模型", extraInfos = {"isBuiltIn:true"},
//            aspect = @KLAspectModel(
//                code = "DS_PROP_KnowledgeItem_KnowledgeItem", name = "知识条目", description = "知识条目数据模型", originType = OriginType.Builtin, category = AspectType.DATA_SCHEMA, properties = @KLFieldDefinitions(fields = {
//                    @KLFieldDefinition(code = "content", name = "内容", description = "知识条目的内容", dataType = "STRING", extraInfos = {"isBuiltIn:true"}),
//                    @KLFieldDefinition(code = "startOffset", name = "起始位置", description = "条目在原文中的起始位置", dataType = "INT", extraInfos = {"isBuiltIn:true"}),
//                    @KLFieldDefinition(code = "endOffset", name = "结束位置", description = "条目在原文中的结束位置", dataType = "INT", extraInfos = {"isBuiltIn:true"})
//            })))
//})
@KLPropertyDefinitions(properties = {
        @KLPropertyDefinition(code = "PROP_KnowledgeItem", name = "知识条目", description = "知识条目", dataType = "ASPECT", aspectType = "数据模型", extraInfos = {"isBuiltIn:true"})
})
@KLPropertyBindings(properties = {
        @KLPropertyBinding(name = "PROP_KnowledgeItem", aspectId = "KnowledgeItemAspectModel", description = "知识条目", extraInfos = {"isBuiltIn:true"})
})
@KLDigitalTwin(code = "KnowledgeItem", name = "知识条目", description = "知识条目")
public class KnowledgeItem extends DigitalTwin {

    @KLServiceDefinition(code = "getContent", name = "获取知识条目的内容", description = "获取知识条目的内容")
    @KLServiceResult(code = "result", name = "获取知识条目的内容", description = "获取知识条目的内容", dataType = "STRING")
    public static String getContent() throws Exception {

        return "";
    }

}
