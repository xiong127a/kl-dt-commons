package com.zb.kl.kldtskeleton.skeleton;

import cn.hutool.core.collection.CollUtil;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Lists;
import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtcommons.common.exceptions.CommonException;
import com.zb.kl.kldtmetadata.metadata.SubscriptionDefinition;
import com.zb.kl.kldtmetadata.metadata.TwinningDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.*;
import com.zb.kl.kldtmetadata.types.*;
import com.zb.kl.kldtmetadata.types.basictypes.IBasicType;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtppp.entity.dto.ColumnDefinition;
import com.zb.kl.kldtskeleton.eventrouting.EventRouter;
import com.zb.kl.kldtskeleton.handlers.IServiceHandler;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestHeader;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
//内置配置项
@KLConfigurationTables(definitions = {
        @KLConfigurationTable(code = "ChunkSet", name = "分段设置", description = "chunk大小设置", multiRow = true,order = 1000, items = {
                @KLFieldDefinition(code = "chunk_type", name = "分段方式设置", dataType = "STRING", description = "分段方式设置", ordinal = 1, extraInfos = {"isRequired:true"}),
                @KLFieldDefinition(code = "MAX_CHUNK_SIZE", name = "通用模式分块最大长度", dataType = "INT", description = "通用模式分块最大长度", ordinal = 2, extraInfos = {"isRequired:true"}),
                @KLFieldDefinition(code = "GENERAL_IDENTIFIER", name = "通用模式分块标识", dataType = "STRING", description = "通用模式分块标识", ordinal = 3, extraInfos = {"isRequired:true"}),
                @KLFieldDefinition(code = "OVERLAP_SIZE", name = "OVERLAP_SIZE", dataType = "INT", description = "通用模式分块重叠大小", ordinal = 4, extraInfos = {"isRequired:true"}),
                @KLFieldDefinition(code = "ParentMode", name = "父块模式", dataType = "STRING", description = "父块模式，段落或全文", ordinal = 5, extraInfos = {"isRequired:true"}),
                @KLFieldDefinition(code = "P_MAX", name = "父块最大长度", dataType = "INT", description = "父子模式分块父块最大长度", ordinal = 6, extraInfos = {"isRequired:true"}),
                @KLFieldDefinition(code = "C_MAX", name = "子块最大长度", dataType = "INT", description = "父子模式分块子块最大长度", ordinal = 7, extraInfos = {"isRequired:true"}),
//                @KLFieldDefinition(code = "C_MIN", name = "子块最小长度", dataType = "INT", description = "父子模式分块子块最小长度", ordinal = 8, extraInfos = {"isRequired:true"}),
                @KLFieldDefinition(code = "PARENT_IDENTIFIER", name = "父块标识符", dataType = "STRING", description = "父子模式分块父块标识符", ordinal = 9, extraInfos = {"isRequired:true"}),
                @KLFieldDefinition(code = "CHILD_IDENTIFIER", name = "子块标识符", dataType = "STRING", description = "父子模式分块子块标识符", ordinal = 10, extraInfos = {"isRequired:true"}),
                @KLFieldDefinition(code = "P_OVERLAP_SIZE", name = "P_OVERLAP_SIZE", dataType = "INT", description = "父子模式分块父块重叠大小", ordinal = 11, extraInfos = {"isRequired:true"})
        }),
        @KLConfigurationTable(code = "TextPreprocessSet", name = "文本预处理设置", description = "文本预处理设置", hidden = true, multiRow = false, order = 1001, items = {
                @KLFieldDefinition(code="ReplaceString",name="文本预处理规则",dataType ="BOOLEAN",description = "替换掉连续的空格、换行符和制表符",ordinal = 1,extraInfos = {"isRequired:true"}),
                @KLFieldDefinition(code="DeleteString",name="删除所有url和Email",dataType ="BOOLEAN",description = "删除所有URL和电子邮件地址",ordinal = 2,extraInfos = {"isRequired:true"})
        }),
        @KLConfigurationTable(code = "IndexSet", name = "索引设置", description = "设置索引", hidden = false, multiRow = false, order = 1002, items = {
                @KLFieldDefinition(code = "IndexMode", name = "索引方式", dataType = "STRING", description = "高质量<向量>、经济<关键字>", ordinal = 1, extraInfos = {"isRequired:true"}),
                @KLFieldDefinition(code = "HighQualityEmbedding", name = "高质量Embeddding模型", dataType = "STRING", description = "高质量-Embedding模型", ordinal = 2, extraInfos = {"isRequired:true"})
        }),
        @KLConfigurationTable(code = "RetrievalSet", name = "检索设置", description = "大模型", hidden = false, multiRow = false, order = 1003, items = {
                @KLFieldDefinition(code = "RetrievalMode", name = "检索模式", dataType = "STRING", description = "向量、全文、混合", ordinal = 1, extraInfos = {"confType:DATASOURCE_VLLM", "isRequired:true"}),
                @KLFieldDefinition(code = "ReRankModel", name = "检索设置", dataType = "STRING", description = "VLLM数据源", ordinal = 1, extraInfos = {"confType:DATASOURCE_VLLM", "isRequired:true"}),
                @KLFieldDefinition(code = "TopK", name = "检索设置", dataType = "STRING", description = "VLLM数据源", ordinal = 1, extraInfos = {"confType:DATASOURCE_VLLM", "isRequired:true"}),
                @KLFieldDefinition(code = "scoreThreshold", name = "Score阈值", dataType = "FLOAT", description = "Score阈值取值范围[0,1]", ordinal = 1, extraInfos = {"confType:DATASOURCE_VLLM", "isRequired:true"}),
                @KLFieldDefinition(code = "MixingWeights", name = "混合权重", dataType = "FLOAT", description = "混合权重取值范围[0,1]###仅混合检索模式有效，且与rerank模型互斥", ordinal = 1, extraInfos = {"confType:DATASOURCE_VLLM", "isRequired:true"}),
                @KLFieldDefinition(code = "EconomicIndexTopK", name = "经济索引", dataType = "INT", description = "经济索引（检索模式倒排索引）topK取值范围[1,10]", ordinal = 1, extraInfos = {"confType:DATASOURCE_VLLM", "isRequired:true"})
        })
})
//内置属性
//文档列表<数据表>字段：文档名称、处理状态、路径、全文条目编码、创建日期、更新日期？
@KLPropertyDefinitions(properties = {
        @KLPropertyDefinition(code = "DocName", name = "文档名称", description = "文档名称", dataType = "STRING", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(code = "ProcessingStatus", name = "处理状态", description = "处理状态", dataType = "STRING", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(code = "DocPath", name = "路径", description = "路径", dataType = "STRING", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(code = "FullTextItemEncoding", name = "全文条目编码", description = "全文条目编码", dataType = "STRING", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(code = "CreateDate", name = "创建日期", description = "创建日期", dataType = "DateTime", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(code = "UpdateDate", name = "更新日期", description = "更新日期", dataType = "DateTime", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"})
                })
//内置关系
//@KLRelationDefinitions(relations = {
//        @KLRelationDefinition(id = Constant.REF_entity_belong_org, code = Constant.REF_entity_belong_org, name = "属于", description = "实体属于某个组织", linkType = LinkType.O2O,
//                modelId = "a2c8d521d473471ba2aece630b8e9845", modelCode = "FileRepository", modelName = "文档库", modelType = ModelType.DigitalTwin,
//                memberName = "本体属于某个组织", memberType = MemberType.Relation, relationshipType = RelationshipType.ASSOCIATION, sourceCode = "KnowledgeBase", sourceType = OriginType.Builtin),
//        @KLRelationDefinition(id = Constant.REF_entity_belong_org, code = Constant.REF_entity_belong_org, name = "属于", description = "实体属于某个组织", linkType = LinkType.O2M,
//                modelId = "KnowledgeItem", modelCode = "KnowledgeItem", modelName = "知识条目", modelType = ModelType.DigitalTwin,
//                memberName = "本体属于某个组织", memberType = MemberType.Relation, relationshipType = RelationshipType.ASSOCIATION, sourceCode = "KnowledgeBase", sourceType = OriginType.Builtin)
//})
//内置事件
// 1.知识条目变化事件
//2.知识条目删除事件
@KLEventDefinitions(events = {
        @KLEventDefinition(code = Constant.DIGITAL_TWIN_PROPERTY_CHANGE_EVENT, name = "知识条目变化事件",
                description = "当知识条目变化时，系统将根据变化条件自动触发该事件",
                category = EventCategory.EVENT, originType = OriginType.Builtin, eventType = EventType.PROPERTY,
                fields = {
                        @KLFieldDefinition(code = "propertyCode", name = "属性编码", dataType = "STRING", description = "值发生变化的属性编码", ordinal = 1),
                        @KLFieldDefinition(code = "oldValue", name = "旧值", dataType = "VARIANT", description = "变化前的属性值", ordinal = 2),
                        @KLFieldDefinition(code = "newValue", name = "新值", dataType = "VARIANT", description = "变化后的属性值", ordinal = 3)
                }),
        @KLEventDefinition(code = Constant.DIGITAL_TWIN_ANY_PROPERTY_EVENT, name = "知识条目删除事件",
                description = "知识条目删除时，触发该事件",
                category = EventCategory.EVENT, originType = OriginType.Builtin, eventType = EventType.PROPERTY,
                fields = {
                        @KLFieldDefinition(code = "propertyCode", name = "属性编码", dataType = "STRING", description = "值发生变化的属性编码", ordinal = 1),
                        @KLFieldDefinition(code = "oldValue", name = "旧值", dataType = "VARIANT", description = "变化前的属性值", ordinal = 2),
                        @KLFieldDefinition(code = "newValue", name = "新值", dataType = "VARIANT", description = "变化后的属性值", ordinal = 3)
                })
})
@KLDigitalTwin(code = "KnowledgeBase", name = "知识库", description = "知识库")
public class KnowledgeBase extends OrganizationModel {
//public class KnowledgeBase {

        protected static final ObjectMapper objectMapper = null;
//        private static final Set<String> innerProperties;

        /*Handler collection*/
//        @JsonIgnore
//        @Getter
//        @Setter
//        protected Map<String, IServiceHandler> serviceHandlerCollection;
        private Map<String, IServiceHandler> eventHandlerCollection;
        private final Map<String, List<SubscriptionDefinition>> eventCodeSubscriptionsCollection = new ConcurrentHashMap<>();
        @Getter
        private Map<String, SubscriptionDefinition> subscriptionDefinitionMap;

        public KnowledgeBase(){
        }

        //###内置属性###
        //文档列表<数据表>字段：文档名称、处理状态、路径、全文条目编码、创建日期、更新日期
//        static {
//                innerProperties = new HashSet<>(6);
//                innerProperties.add("DocName");
//                innerProperties.add("ProcessingStatus");
//                innerProperties.add("DocPath");
//                innerProperties.add("FullTextItemEncoding");
//                innerProperties.add("CreateDate");
//                innerProperties.add("UpdateDate");
//                objectMapper = new ObjectMapper();
//                objectMapper.registerModule(new JavaTimeModule());
//        }

        //=========================内置服务===========================

        //1.新增知识//知识内容入库处理全流程，入参为
        @KLServiceDefinition(code = "Gain_Knowledge", name = "新增知识", description = "知识入库全流程", category = CategoryType.EVENT)
        @KLServiceResult(code = "result", name = "新增知识", description = "知识入库全流程", dataType = "NOTHING")
        public DataSet Gain_Knowledge(
                @KLServiceParameter(code = "Knowledge", name = "新增知识", description = "将新增的知识入库", dataType = "object") Object rawData
        ) throws Exception {
//                byte[] inputStream=transformData(rawData); // 1.转换各种数据为 InputStream
                String tikaString= Extract_Data(transformData(rawData)); //2.通过tika 提取数据，
//                String tikaString="";
                DataSet dataSet = Text_Segmentation_Model(tikaString,"generalChun");//3.对解析后的文本分块
                //对分块结果进行向量化
//                DataSet dataSet1 = Embedding_Model(dataSet);
                return dataSet;
                //解析分块向量化后入库

        }
        //1.数据格式转换为统一的InputStream以作为内容提取的输入，目前输入有两种格式：字节数组和文档//接收指定文本内容（字节数组），返回提取文档内容【可重写】
        @KLServiceDefinition(code = "transformData", name = "内容提取", description = "接收指定文本内容（字节数组），返回提取文档内容", category = CategoryType.EVENT)
        @KLServiceResult(code = "result", name = "内容提取", description = "从指定文档内容提取出的内容", dataType = "InputStream")
        public byte[] transformData(
                @KLServiceParameter(code = "file", name = "内容提取", description = "内容提取", dataType = "OBJECT") Object rawData) throws Exception {
                byte[] inputStream = null;
                if(rawData instanceof String){
                        inputStream =Files.readAllBytes(Paths.get((String) rawData));
                }else if(rawData instanceof byte[]){
                        inputStream=(byte[]) rawData;
                }
                return inputStream;
        }
        //2.文档内容提取//接收指定文档库、指定路径文件，返回提取文档内容【可重写】，
        @KLServiceDefinition(code = "Extract_Data", name = "内容提取", description = "接收指定文档库、指定路径文件，返回提取文档内容", category = CategoryType.EVENT)
        @KLServiceResult(code = "result", name = "内容提取", description = "从指定文档提取出的内容", dataType = "STRING")
        public String Extract_Data(
                @KLServiceParameter(code = "Extract_Model", name = "内容提取", description = "内容提取", dataType = "STRING") byte[] file) throws Exception {
                ExtractModel1 extractModel = new ExtractModel1();
                String resultText = extractModel.extract(file);
                return resultText;
        }

        public void main(String[] args) throws Exception {
                String file= "D:/work/knowledge_base_system/src/main/java/org/example/knowledgebase/chunker/t.txt";
                byte[] files = Files.readAllBytes(Paths.get(file));
                DataSet a =Gain_Knowledge(file);
                System.out.println(a);
        }
        //3.文档内容分块//返回结构按分段配置结构定义，分段配置参数可选，也用于客户端预览【可重写】
        @KLServiceDefinition(code = "Text_Segmentation_Model", name = "文档内容分块", description = "接收指定文档库、指定路径文件，返回提取文档内容【可重写】", category = CategoryType.ENTITY)
        @KLServiceResult(code = "result", name = "文档内容分块", description = "文档内容分块", dataType = "NOTHING")
        public DataSet Text_Segmentation_Model(
                @KLServiceParameter(code = "RawText", name = "待分块文档", description = "待分块文档", dataType = "STRING") String rawText,

                @KLServiceParameter(code = "chunkType", name = "分块模式", description = "分块模式", dataType = "STRING") String chunkType
        ) throws Exception {
                TextChuncks textChuncks=new TextChuncks();
                JSONObject cset = new JSONObject();
                cset.put("C_MAX",200);
                cset.put("PARENT_IDENTIFIER","\\n\\s*\\n");
                cset.put("P_OVERLAP_SIZE",15);
                cset.put("P_MAX",600);
                cset.put("CHILD_IDENTIFIER","。");
//                DataSet tt  = parentchildchunk(t,cset);
                cset.put("MAX_CHUNK_SIZE",500);
                cset.put("GENERAL_IDENTIFIER","\\n\\s*\\n");
                cset.put("OVERLAP_SIZE",15);
//                DataSet dataSet = textChuncks.generalchunks(rawText,cset);
                DataSet dataSet = textChuncks.chooseMode(rawText,cset,chunkType);//generalChunk

                return dataSet;
        }
        //4.向量索引//按照分块结果，依照索引配置，将索引文本块转换成向量【可重写】  直接调用向量化模型
        @KLServiceDefinition(code = "Embedding_Model", name = "文档内容分块", description = "接收指定文档库、指定路径文件，返回提取文档内容", category = CategoryType.ENTITY)
        @KLServiceResult(code = "result", name = "文档内容分块", description = "文档内容分块", dataType = "NOTHING")
        public DataSet Embedding_Model(
                @KLServiceParameter(code = "chunks", name = "文档分块结果", description = "文档分块结果", dataType = "DataSet") DataSet dataSet
//                @KLServiceParameter(code = "chunkType", name = "分块模式", description = "分块模式", dataType = "STRING") String chunkType
        ) throws Exception {
                TextVectorizer textVectorizer=new TextVectorizer();
                for (KVCollection ochunk : dataSet.getData()) {
                        JSONObject chunk = (JSONObject) ochunk.getValue("json");
                        if(chunk.has("childChunks")){
                                JSONArray child_items=chunk.getJSONArray("childChunks");
                                for(int i=0;i<=child_items.length()-1;i++){
                                       JSONObject chunk_item = child_items.getJSONObject(i);
                                       List<String> chunk_text=new ArrayList<>();
                                       chunk_text.add(chunk_item.getString("text"));
                                       JSONObject vec = textVectorizer.vectorize(chunk_text);
                                       JSONObject embedding = vec.getJSONArray("data").getJSONObject(0);
                                       JSONArray  e= embedding.getJSONArray("embedding");
                                       chunk_item.put("vectors",e);
                                       System.out.println("////");
                                }

//                                for(JSONObject c:chunk.get("childChunks")){
//                                }
                        }
                }
                return dataSet;
        }

        //5.索引存储//按照检索配置，将向量索引、全文检索保存至manticore search，并建立与条目关系
        @KLServiceDefinition(code = "saveIndex", name = "索引存储", description = "从知识库检索出相关文本", category = CategoryType.ENTITY)
        @KLServiceResult(code = "result", name = "文本块", description = "文本块", dataType = "NOTHING")
        public void saveIndex(
                @KLServiceParameter(code = "String", name = "查询文本", description = "查询文本", dataType = "STRING") DataSet dataSet
        ) throws Exception {
                //String tableName;
                //    String columnName;
                //    String columnType;
                //    Boolean isVector;
                //@KLFieldDefinition(code = "content", name = "块知识条目的内容", description = "解析源数据后的内容", dataType = "STRING", extraInfos = {"isBuiltIn:true"}),
                //                        @KLFieldDefinition(code = "chunkId", name = "块Id", description = "块的Id", dataType = "INT", extraInfos = {"isBuiltIn:true"}),
                //                        @KLFieldDefinition(code = "vector", name = "向量化的块", description = "向量化的块", dataType = "FLOAT", extraInfos = {"isBuiltIn:true"}),
                //                        @KLFieldDefinition(code = "parentId", name = "父块Id", description = "块的父块Id", dataType = "INT", extraInfos = {"isBuiltIn:true"})
                List<ColumnDefinition> columns=new ArrayList<>();
                for (KVCollection ochunk : dataSet.getData()) {
                        JSONObject chunk = (JSONObject) ochunk.getValue("json");
                        if (chunk.has("childChunks")) {
                                JSONArray child_items = chunk.getJSONArray("childChunks");
                                for (int i = 0; i <= child_items.length() - 1; i++) {
                                        JSONObject chunk_item = child_items.getJSONObject(i);
                                        List<String> chunk_text = new ArrayList<>();
                                        chunk_text.add(chunk_item.getString("text"));
                                        ColumnDefinition cd=new ColumnDefinition();
//                                        cd.setTableName("");
//                                        cd.getIsVector(True);
//                                        cd.getColumnName();

                                }
                        }
                }


        }
        //6.召回重排//按照检索配置，对检索结果进行重排，返回TopK结果【可重写】，
        @KLServiceDefinition(code = "ReRanker_Model", name = "重排", description = "按照检索配置，对检索结果进行重排，返回TopK结果", category = CategoryType.ENTITY)
        @KLServiceResult(code = "result", name = "文档内容分块", description = "文档内容分块", dataType = "NOTHING")
        public void ReRanker_Model(
                @KLServiceParameter(code = "String", name = "待分块文档", description = "待分块文档", dataType = "STRING") String query,
                @KLServiceParameter(code = "String", name = "前K个结果", description = "前K个结果", dataType = "INT") int topK,
                @KLServiceParameter(code = "String", name = "待重排列表", description = "待重排的文本列表", dataType = "STRING") List<String> docs
        ) throws Exception {

                TextReRank textReRank=new TextReRank();


        }
        //6.知识召回//含可选参数【是否递归】
        @KLServiceDefinition(code = "retrieve", name = "知识召回", description = "从知识库检索出相关文本", category = CategoryType.ENTITY)
        @KLServiceResult(code = "result", name = "文本块列表", description = "文本块列表", dataType = "STRING_ARRAY")
        public void retrieve(
                @KLServiceParameter(code = "String", name = "查询文本", description = "查询文本", dataType = "STRING") String query
        ) throws Exception {
                //直接调用retrieve方法

        }
        //7.获取知识条目//含可选参数【是否递归】
        @KLServiceDefinition(code = "get_Knowledge_Item", name = "获取知识条目", description = "获取知识条目", category = CategoryType.ENTITY)
        @KLServiceResult(code = "result", name = "文档内容分块", description = "文档内容分块", dataType = "NOTHING")
        public void get_Knowledge_Item(
                @KLServiceParameter(code = "RawText", name = "待分块文档", description = "待分块文档", dataType = "STRING") String rawText,
                @KLServiceParameter(code = "organizationId", name = "所属组织实体id", description = "所属组织实体id", dataType = "STRING") String organizationId
        ) throws Exception {
                //直接调用TextChuncks()


        }
        //8.获取文档列表//含可选参数【是否递归】，是检索得到的文本块，根据文本块获取他原本属于哪个文档吗？
        @KLServiceDefinition(code = "get_doc_list", name = "获取知识条目", description = "获取知识条目", category = CategoryType.ENTITY)
        @KLServiceResult(code = "result", name = "文档内容分块", description = "文档内容分块", dataType = "NOTHING")
        public void get_doc_list(
                @KLServiceParameter(code = "RawText", name = "待分块文档", description = "待分块文档", dataType = "STRING") String rawText,
                @KLServiceParameter(code = "organizationId", name = "所属组织实体id", description = "所属组织实体id", dataType = "STRING") String organizationId
        ) throws Exception {
                //

        }
        //9.删除知识条目//参数支持多选，
        @KLServiceDefinition(code = "delete_Knowledge_Item", name = "获取知识条目", description = "获取知识条目", category = CategoryType.ENTITY)
        @KLServiceResult(code = "result", name = "文档内容分块", description = "文档内容分块", dataType = "NOTHING")
        public void delete_Knowledge_Item(
                @KLServiceParameter(code = "RawText", name = "待分块文档", description = "待分块文档", dataType = "STRING") String rawText,
                @KLServiceParameter(code = "organizationId", name = "所属组织实体id", description = "所属组织实体id", dataType = "STRING") String organizationId
        ) throws Exception {
                //

        }
        //10.更新知识/接收指定文档库、指定路径文件
        @KLServiceDefinition(code = "update_Knowledge", name = "更新知识", description = "更新知识/接收指定文档库、指定路径文件", category = CategoryType.ENTITY)
        @KLServiceResult(code = "result", name = "更新知识", description = "更新知识", dataType = "NOTHING")
        public void update_Knowledge(
                @KLServiceParameter(code = "RawText", name = "待分块文档", description = "待分块文档", dataType = "STRING") String rawText,
                @KLServiceParameter(code = "organizationId", name = "所属组织实体id", description = "所属组织实体id", dataType = "STRING") String organizationId
        ) throws Exception {
                //

        }

        //=========================内置服务 结束===========================


        //=========================内置订阅开始===========================
//        1.订阅文档库文档变化事件//自动触发新增or史新知识服务
        //======================内置订阅结束====================

}
