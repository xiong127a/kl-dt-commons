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
//1.文档列表 <数据表>字段:文档名称、处理状态、路径、全文条目编码、创建日期、更新日期..…
// 2.更新记录<数据模型>+时序字段:知识条目编码、操作类型(新增、修改、删除)、用户ID…:
@KLPropertyDefinitions(properties = {
        @KLPropertyDefinition(code = "uniqueId", name = "唯一id", description = "唯一id", dataType = "STRING", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(code = "knowledgeItemCode", name = "知识条目编码", description = "知识条目编码", dataType = "STRING", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(code = "knowledgeItemCode", name = "知识条目编码", description = "知识条目编码", dataType = "STRING", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(code = "processType", name = "操作类型", description = "操作类型(新增、修改、删除)", dataType = "STRING", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(code = "useID", name = "用户ID", description = "用户ID", dataType = "STRING", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(code = "createTime", name = "创建日期", description = "创建日期", dataType = "TIMESTAMP", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(code = "updateTime", name = "更新日期", description = "更新日期", dataType = "TIMESTAMP", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"})
})
@KLAspectModel(code = "KnowledgeBaseUpdateRecordAspectModel", name = "更新记录", description = "更新记录", category = AspectType.DATA_TABLE)
public class KnowledgeBaseUpdateRecordAspectModel extends DataTableModel {
}
