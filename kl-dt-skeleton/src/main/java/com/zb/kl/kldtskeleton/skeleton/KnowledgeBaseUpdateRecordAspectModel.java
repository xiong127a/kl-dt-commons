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
//1.文档列表 <数据表>字段:文档名称、处理状态、路径、全文条目编码、创建日期、更新日期..…
// 2.更新记录<数据模型>+时序字段:知识条目编码、操作类型(新增、修改、删除)、用户ID…:
@KLPropertyDefinitions(properties = {
        @KLPropertyDefinition(code = "KnowledgeItemCode", name = "知识条目编码", description = "知识条目编码", dataType = "STRING", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(code = "ProcessType", name = "操作类型", description = "操作类型(新增、修改、删除)", dataType = "STRING", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(code = "UseID", name = "用户ID", description = "用户ID", dataType = "STRING", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(code = "UpdateDate", name = "更新日期", description = "更新日期", dataType = "DateTime", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"})
})
@KLAspectModel(code = "KnowledgeBaseUpdateRecordAspectModel", name = "更新记录", description = "更新记录")
public class KnowledgeBaseUpdateRecordAspectModel extends AspectModel {
}
