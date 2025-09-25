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
        @KLPropertyDefinition(code = "name", name = "名称", description = "文档名称", dataType = "STRING", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(code = "size", name = "数据量", description = "数据量", dataType = "STRING", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(code = "mode", name = "分段模式", description = "分段模式", dataType = "STRING", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(code = "indexingTechnique", name = "索引方式", description = "索引方式", dataType = "STRING", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(code = "config", name = "配置", description = "配置", dataType = "String", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(code = "status", name = "处理状态", description = "处理状态", dataType = "STRING", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(code = "enableStatus", name = "启用状态", description = "启用状态(true:启用; false:禁用)", dataType = "BOOLEAN", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(code = "path", name = "路径", description = "路径", dataType = "STRING", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(code = "twinCode", name = "条目本体编码", description = "条目本体编码", dataType = "STRING", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(code = "entityCode", name = "条目实体编码", description = "条目实体编码", dataType = "STRING", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(code = "createTime", name = "创建时间", description = "创建时间", dataType = "TIMESTAMP", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(code = "updateTime", name = "更新时间", description = "更新时间", dataType = "TIMESTAMP", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"})
})
@KLAspectModel(code = "KnowledgeBaseDocListAspectModel", name = "文档列表", description = "知识库", category = AspectType.DATA_TABLE)
public class KnowledgeBaseDocListAspectModel extends DataTableModel {
}
