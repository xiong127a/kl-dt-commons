package com.zb.kl.kldtskeleton.skeleton;

import com.zb.kl.kldtmetadata.metadata.annotations.KLAspectModel;
import com.zb.kl.kldtmetadata.metadata.annotations.KLPropertyDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLPropertyDefinitions;

/**
 * 知识条目数字模型（数据模型）
 *
 * @author qianyue
 * @since 2025-09-04
 */
@KLPropertyDefinitions(properties = {
//        @KLPropertyDefinition(code = "PROP_KnowledgeItem", name = "知识条目", description = "知识条目", dataType = "ASPECT", aspectType = "数据模型", extraInfos = {"isBuiltIn:true"}),
//        @KLPropertyDefinition(code = "content", name = "知识条目的内容", description = "解析源数据后的内容", dataType = "STRING", extraInfos = {"isBuiltIn:true"}),
        @KLPropertyDefinition(code = "docId", name = "源数据Id", description = "源数据Id", dataType = "INT", aspectType = "数据模型", extraInfos = {"isBuiltIn:true"}),
        @KLPropertyDefinition(code = "sourcePath", name = "源文件路径", description = "源文件路径(文档库中相对路径)", dataType = "STRING", aspectType = "数据模型", extraInfos = {"isBuiltIn:true"}),
        @KLPropertyDefinition(code = "chunkingType", name = "分段方式", description = "分段方式:通用/父子", dataType = "STRING", aspectType = "数据模型", extraInfos = {"isBuiltIn:true"})
})
@KLAspectModel(code = "KnowledgeFullTextItemAspectModel", name = "知识全文条目", description = "知识")
public class KnowledgeFullTextItemAspectModel extends AspectModel {
}
