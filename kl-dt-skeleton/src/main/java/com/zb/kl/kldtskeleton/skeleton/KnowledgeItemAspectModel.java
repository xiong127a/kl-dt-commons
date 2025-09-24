package com.zb.kl.kldtskeleton.skeleton;

import com.zb.kl.kldtmetadata.metadata.annotations.*;
import com.zb.kl.kldtmetadata.types.AspectType;
import com.zb.kl.kldtmetadata.types.OriginType;

/**
 * 知识条目数字模型（数据模型）
 *
 * @author qianyue
 * @since 2025-09-04
 */
@KLPropertyDefinitions(properties = {
        @KLPropertyDefinition(code = "itemCode", name = "知识条目编码", description = "知识条目的编码", dataType = "STRING", extraInfos = {"isBuiltIn:true"}),
    @KLPropertyDefinition(code = "content", name = "内容", description = "知识条目的内容", dataType = "STRING", extraInfos = {"isBuiltIn:true"}),
    @KLPropertyDefinition(code = "startOffset", name = "起始位置", description = "条目在原文中的起始位置", dataType = "INT", extraInfos = {"isBuiltIn:true"}),
    @KLPropertyDefinition(code = "endOffset", name = "结束位置", description = "条目在原文中的结束位置", dataType = "INT", extraInfos = {"isBuiltIn:true"})
})
@KLAspectModel(code = "KnowledgeItemAspectModel", name = "知识条目", description = "知识条目", category = AspectType.DATA_SCHEMA)
public class KnowledgeItemAspectModel extends DataTableModel {
}
