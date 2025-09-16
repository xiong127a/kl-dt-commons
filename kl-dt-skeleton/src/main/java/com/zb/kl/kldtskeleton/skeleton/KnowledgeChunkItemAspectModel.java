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
//        @KLPropertyDefinition(code = "content", name = "块知识条目的内容", description = "解析源数据后的内容", dataType = "STRING", extraInfos = {"isBuiltIn:true"}),
        @KLPropertyDefinition(code = "chunkId", name = "块Id", description = "块的Id", dataType = "String", extraInfos = {"isBuiltIn:true"}),
//        @KLPropertyDefinition(code = "vector", name = "向量化的块", description = "向量化的块", dataType = "FLOAT", extraInfos = {"isBuiltIn:true"}),
        @KLPropertyDefinition(code = "parentId", name = "父块Id", description = "块的父块Id", dataType = "String", extraInfos = {"isBuiltIn:true"})
})
@KLAspectModel(code = "KnowledgeChunkItemAspectModel", name = "知识分块条目", description = "知识分块条目")
public class KnowledgeChunkItemAspectModel extends AspectModel {
}
