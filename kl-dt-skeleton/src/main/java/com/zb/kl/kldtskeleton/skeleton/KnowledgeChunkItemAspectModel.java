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
//        @KLPropertyDefinition(code = "chunkId", name = "块Id", description = "块的Id", dataType = "String", extraInfos = {"isBuiltIn:true"}),
//        @KLPropertyDefinition(code = "parentId", name = "父块Id", description = "块的父块Id", dataType = "String", extraInfos = {"isBuiltIn:true"}),
        @KLPropertyDefinition(code = "fullTextCode", name = "知识全文条目编码", description = "知识全文条目编码", dataType = "STRING", extraInfos = {"isBuiltIn:true"}),
        @KLPropertyDefinition(code = "sectionCode", name = "知识分段条目编码", description = "知识分段条目编码", dataType = "STRING", extraInfos = {"isBuiltIn:true"})
})
@KLAspectModel(code = "KnowledgeChunkItemAspectModel", name = "知识分块条目", description = "知识分块条目", category = AspectType.DATA_SCHEMA)
public class KnowledgeChunkItemAspectModel extends DataTableModel {
}
