package com.zb.kl.kldtskeleton.skeleton;

import com.zb.kl.kldtmetadata.metadata.annotations.KLAspectModel;
import com.zb.kl.kldtmetadata.metadata.annotations.KLFieldDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLPropertyDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLPropertyDefinitions;

/**
 * 知识条目数字模型（数据模型）
 *
 * @author qianyue
 * @since 2025-09-04
 */
@KLPropertyDefinitions(properties = {
        @KLPropertyDefinition(code = "docId", name = "源数据Id", description = "源数据Id", dataType = "INT", extraInfos = {"isBuiltIn:true"}),
//        @KLPropertyDefinition(code = "startOffset", name = "起始位置", description = "条目在原文中的起始位置", dataType = "INT", extraInfos = {"isBuiltIn:true"}),
//        @KLPropertyDefinition(code = "endOffset", name = "结束位置", description = "条目在原文中的结束位置", dataType = "INT", extraInfos = {"isBuiltIn:true"})
})
@KLAspectModel(code = "KnowledgeSectionItemAspectModel", name = "知识全文条目", description = "知识")
public class KnowledgeSectionItemAspectModel extends AspectModel {
}
