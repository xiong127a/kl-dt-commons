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
        @KLPropertyDefinition(code = "mode", name = "分段方式", dataType = "STRING", description = "分段方式 (custom:通用; hierarchical:父子分段;)", extraInfos = {"isRequired:true", "defaultValue:custom"}),
        @KLPropertyDefinition(code = "segmentationMaxTokens", name = "分段最大长度", dataType = "INT", description = "分段最大长度", extraInfos = {"isRequired:true", "defaultValue:500"}),
        @KLPropertyDefinition(code = "segmentationSeparator", name = "分段标识符", dataType = "STRING", description = "分段标识符", extraInfos = {"isRequired:true", "defaultValue:\\n\\n"}),
        @KLPropertyDefinition(code = "segmentationChunkOverlap", name = "分段重叠大小", dataType = "INT", description = "分段重叠大小", extraInfos = {"isRequired:true", "defaultValue:50"}),
        @KLPropertyDefinition(code = "parentMode", name = "父块模式", dataType = "STRING", description = "父块作用上下文 (paragraph:段落; full-doc:全文;)", extraInfos = {"isRequired:true", "defaultValue:paragraph"}),
        @KLPropertyDefinition(code = "subchunkSegmentationSeparator", name = "子块分段标识符", dataType = "STRING", description = "子块分段标识符", extraInfos = {"isRequired:true", "defaultValue:\\n"}),
        @KLPropertyDefinition(code = "subchunkSegmentationMaxTokens", name = "子块分段最大长度", dataType = "INT", description = "子块分段最大长度", extraInfos = {"isRequired:true", "defaultValue:200"}),
        @KLPropertyDefinition(code = "sourcePath", name = "源文件路径", description = "源文件路径(文档库中相对路径)", dataType = "STRING", aspectType = "数据模型", extraInfos = {"isBuiltIn:true"})
})
@KLAspectModel(code = "KnowledgeFullTextItemAspectModel", name = "知识全文条目", description = "知识", category = AspectType.DATA_SCHEMA)
public class KnowledgeFullTextItemAspectModel extends DataTableModel {
}
