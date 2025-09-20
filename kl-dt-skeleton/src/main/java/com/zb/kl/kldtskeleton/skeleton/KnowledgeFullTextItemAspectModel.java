package com.zb.kl.kldtskeleton.skeleton;

import com.zb.kl.kldtmetadata.metadata.annotations.KLAspectModel;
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
        @KLPropertyDefinition(code = "maxChunkSize", name = "通用模式分块最大长度", dataType = "INT", description = "通用模式分块最大长度",extraInfos = {"isRequired:true"}),
        @KLPropertyDefinition(code = "generalIdentifier", name = "通用模式分块标识", dataType = "STRING", description = "通用模式分块标识",extraInfos = {"isRequired:true"}),
        @KLPropertyDefinition(code = "overlapSize", name = "通用模式分块重叠大小", dataType = "INT", description = "通用模式分块重叠大小",  extraInfos = {"isRequired:true"}),
        @KLPropertyDefinition(code = "parentMode", name = "父块模式", dataType = "STRING", description = "父块模式，段落或全文", extraInfos = {"isRequired:true"}),
        @KLPropertyDefinition(code = "pMax", name = "父块最大长度", dataType = "INT", description = "父子模式分块父块最大长度", extraInfos = {"isRequired:true"}),
        @KLPropertyDefinition(code = "cMax", name = "子块最大长度", dataType = "INT", description = "父子模式分块子块最大长度", extraInfos = {"isRequired:true"}),
        @KLPropertyDefinition(code = "parentIdentifier", name = "父块标识符", dataType = "STRING", description = "父子模式分块父块标识符", extraInfos = {"isRequired:true"}),
        @KLPropertyDefinition(code = "childIdentifier", name = "子块标识符", dataType = "STRING", description = "父子模式分块子块标识符", extraInfos = {"isRequired:true"}),
        @KLPropertyDefinition(code = "pOverlapSize", name = "P_OVERLAP_SIZE", dataType = "INT", description = "父子模式分块父块重叠大小", extraInfos = {"isRequired:true"}),
        @KLPropertyDefinition(code = "sourcePath", name = "源文件路径", description = "源文件路径(文档库中相对路径)", dataType = "STRING", aspectType = "数据模型", extraInfos = {"isBuiltIn:true"}),
        @KLPropertyDefinition(code = "chunkingType", name = "分段方式", description = "分段方式:通用/父子", dataType = "STRING", aspectType = "数据模型", extraInfos = {"isBuiltIn:true"})
})
@KLAspectModel(code = "KnowledgeFullTextItemAspectModel", name = "知识全文条目", description = "知识", category = AspectType.DATA_TABLE)
public class KnowledgeFullTextItemAspectModel extends AspectModel {
}
