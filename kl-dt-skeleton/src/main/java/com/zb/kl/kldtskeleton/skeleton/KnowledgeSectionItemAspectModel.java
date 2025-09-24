package com.zb.kl.kldtskeleton.skeleton;

import com.zb.kl.kldtmetadata.metadata.annotations.KLAspectModel;
import com.zb.kl.kldtmetadata.metadata.annotations.KLFieldDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLPropertyDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLPropertyDefinitions;
import com.zb.kl.kldtmetadata.types.AspectType;

/**
 * 知识条目数字模型（数据模型）
 *
 * @author qianyue
 * @since 2025-09-04
 */
@KLPropertyDefinitions(properties = {
//        @KLPropertyDefinition(code = "code", name = "编码", description = "知识条目的编码", dataType = "STRING", extraInfos = {"isBuiltIn:true"}),
        @KLPropertyDefinition(code = "fullTextCode", name = "知识全文编码", description = "知识全文编码", dataType = "STRING", extraInfos = {"isBuiltIn:true"}),
})
@KLAspectModel(code = "KnowledgeSectionItemAspectModel", name = "知识全文条目", description = "知识", category = AspectType.DATA_SCHEMA)
public class KnowledgeSectionItemAspectModel extends DataTableModel {
}
