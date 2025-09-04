package com.zb.kl.kldtskeleton.skeleton;

import com.zb.kl.kldtmetadata.metadata.annotations.*;
import com.zb.kl.kldtmetadata.types.CategoryType;


@KLPropertyDefinitions(properties = {
    @KLPropertyDefinition(code = "Prop_Item_Base_Info", name = "条目基本信息", description = "只是条目的基本信息", dataType = "ASPECT", aspectType = "数据模型", extraInfos = {"isBuiltIn:true"},
            aspect = @KLDataSchemaDefinition(
                code = "Aspect_Knowledge_item_base_info", name = "", description = "",extraInfos = {"isBuiltIn:true"}, attributes = {
                    @KLFieldDefinition(code = "content", name = "知识条目的内容", description = "知识条目的内容", dataType = "STRING", extraInfos = {"isBuiltIn:true"}),
                    @KLFieldDefinition(code = "startOffset", name = "起始位置", description = "条目在原文中的起始位置", dataType = "INT", extraInfos = {"isBuiltIn:true"}),
                    @KLFieldDefinition(code = "endOffset", name = "结束位置", description = "条目在原文中的结束位置", dataType = "INT", extraInfos = {"isBuiltIn:true"})
            }))
})
@KLDigitalTwin(code = "Knowledgeltem", name = "知识全文条目", description = "知识")
public class Knowledgeltem extends DigitalTwin {

    @KLServiceDefinition(code = "getKnowledgeItem", name = "获取知识条目的内容", description = "获取知识条目的内容", category = CategoryType.EVENT)
    @KLServiceResult(code = "result", name = "获取知识条目的内容", description = "获取知识条目的内容", dataType = "STRING")
    public static String getKnowledgeItem() throws Exception {

        return "";
    }

}
