package com.zb.kl.kldtskeleton.skeleton;

import cn.hutool.core.convert.Convert;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntityConfig;
import com.zb.kl.kldtmetadata.metadata.TwinningDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.*;
import com.zb.kl.kldtmetadata.types.*;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtppp.entity.dto.ColumnDefinition;
import com.zb.kl.kldtppp.entity.dto.ColumnValue;
import com.zb.kl.kldtppp.entity.dto.TableData;
import com.zb.kl.kldtppp.manticoresearch.EmbeddingSearchService;
import com.zb.kl.kldtskeleton.entity.LocalStoreInfo;
import com.zb.kl.kldtskeleton.managers.DigitalTwinManager;
import com.zb.kl.kldtskeleton.utils.IgniteCacheAble;
import com.zb.kl.kldtskeleton.utils.SpringContextUtil;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import lombok.AccessLevel;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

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
                @KLFieldDefinition(code="replaceString",name="文本预处理规则",dataType ="BOOLEAN",description = "替换掉连续的空格、换行符和制表符",ordinal = 1,extraInfos = {"isRequired:true"}),
                @KLFieldDefinition(code="deleteString",name="删除所有url和Email",dataType ="BOOLEAN",description = "删除所有URL和电子邮件地址",ordinal = 2,extraInfos = {"isRequired:true"})
        }),
        @KLConfigurationTable(code = "IndexSet", name = "索引设置", description = "设置索引", hidden = false, multiRow = false, order = 1002, items = {
                @KLFieldDefinition(code = "indexMode", name = "索引方式", dataType = "STRING", description = "高质量<向量>、经济<关键字>", ordinal = 1, extraInfos = {"isRequired:true"}),
                @KLFieldDefinition(code = "highQualityEmbedding", name = "高质量Embedding模型", dataType = "STRING", description = "高质量-Embedding模型", ordinal = 2, extraInfos = {"isRequired:true"})
        }),
        //TODO:
        @KLConfigurationTable(code = "RetrievalSet", name = "检索设置", description = "检索设置", hidden = false, multiRow = false, order = 1003, items = {
                @KLFieldDefinition(code = "retrievalMode", name = "检索模式", dataType = "STRING", description = "向量、全文、混合", ordinal = 1, extraInfos = {"isRequired:true"}),
                @KLFieldDefinition(code = "reRankModel", name = "重排模型", dataType = "STRING", description = "重排模型", ordinal = 2, extraInfos = {"isRequired:true"}),
                @KLFieldDefinition(code = "topK", name = "topK个结果", dataType = "INT", description = "前K个结果", ordinal = 3, extraInfos = {"isRequired:true"}),
                @KLFieldDefinition(code = "scoreThreshold", name = "Score阈值", dataType = "FLOAT", description = "Score阈值取值范围[0,1]", ordinal = 4, extraInfos = {"isRequired:true"}),
                @KLFieldDefinition(code = "mixingWeights", name = "混合权重", dataType = "FLOAT", description = "混合权重取值范围[0,1]###仅混合检索模式有效，且与reRank模型互斥", ordinal = 5, extraInfos = {"isRequired:true"}),
                @KLFieldDefinition(code = "economicIndexTopK", name = "经济索引", dataType = "INT", description = "经济索引（检索模式倒排索引）topK取值范围[1,10]", ordinal = 6, extraInfos = {"isRequired:true"})
        })
})
//内置属性
//文档列表<数据表>字段：文档名称、处理状态、路径、全文条目编码、创建日期、更新日期？ //TODO:
@KLPropertyDefinitions(properties = {
        @KLPropertyDefinition(code = "PROP_KnowledgeBase", name = "知识库", description = "知识库", dataType = "ASPECT", aspectType = "数据模型", extraInfos = {"isBuiltIn:true"}),
})
@KLPropertyBindings(properties = {
        @KLPropertyBinding(name = "PROP_KnowledgeBase", aspectId = "KnowledgeItemAspectModel", description = "知识库", extraInfos = {"isBuiltIn:true"})
})

//内置关系
@KLRelationDefinitions(relations = {
//        @KLRelationDefinition(id = "FileRepository", code = "FileRepository", name = "属于", description = "实体属于某个组织", linkType = LinkType.O2O,
//                modelId = "FileRepository", modelCode = "FileRepository", modelName = "文档库", modelType = ModelType.DigitalTwin,
//                memberName = "本体属于某个组织", memberType = MemberType.Relation, relationshipType = RelationshipType.ASSOCIATION, sourceCode = "KnowledgeBase", sourceType = OriginType.Builtin),
        @KLRelationDefinition(id = "KnowledgeFullTextItem", code = "KnowledgeFullTextItem", name = "属于", description = "实体属于某个组织", linkType = LinkType.O2M,
                modelId = "KnowledgeFullTextItem", modelCode = "KnowledgeFullTextItem", modelName = "知识全文条目", modelType = ModelType.DigitalTwin,
                memberName = "本体属于某个组织", memberType = MemberType.Relation, relationshipType = RelationshipType.ASSOCIATION, sourceCode = "KnowledgeBase", sourceType = OriginType.Builtin)
})
//内置事件
// 1.知识条目变化事件
//2.知识条目删除事件
@KLEventDefinitions(events = {
        @KLEventDefinition(code = Constant.KNOWLEDGEBASE_GAIN_COMPLETED_EVENT, name = "知识入库完成事件",
                description = "当知识入库完成时触发该事件",
                category = EventCategory.EVENT, originType = OriginType.Builtin, eventType = EventType.ENTITY,
                fields = {
                        @KLFieldDefinition(code = "fileCode", name = "文档编码", dataType = "STRING", description = "新增条目的编码", ordinal = 1),
                        @KLFieldDefinition(code = "isSuccess", name = "入库是否成功", dataType = "BOOLEAN", description = "知识入库是否成功", ordinal = 2),
                        @KLFieldDefinition(code = "startTime", name = "入库开始时间", dataType = "TIMESTAMP", description = "知识入库是否成功", ordinal = 3),
                        @KLFieldDefinition(code = "endTime", name = "入库结束时间", dataType = "TIMESTAMP", description = "知识入库是否成功", ordinal = 4),
                        @KLFieldDefinition(code = "resultsDescription", name = "入库结果说明", dataType = "STRING", description = "知识入库是否成功", ordinal = 5),
                }),
        @KLEventDefinition(code = Constant.KNOWLEDGEBASE_ITEM_CREATE_EVENT, name = "知识条目新增事件",
                description = "当知识条目变化时，系统将根据变化条件自动触发该事件",
                category = EventCategory.EVENT, originType = OriginType.Builtin, eventType = EventType.ENTITY,
                fields = {
                        @KLFieldDefinition(code = "itemCode", name = "条目编码", dataType = "STRING", description = "新增条目的编码", ordinal = 1)
                }),
        @KLEventDefinition(code = Constant.KNOWLEDGEBASE_ITEM_DELETE_EVENT, name = "知识条目删除事件",
                description = "知识条目删除时，触发该事件",
                category = EventCategory.EVENT, originType = OriginType.Builtin, eventType = EventType.ENTITY,
                fields = {
                        @KLFieldDefinition(code = "itemCode", name = "条目编码", dataType = "STRING", description = "删除条目的编码", ordinal = 1),
                        @KLFieldDefinition(code = "timestamp", name = "删除时间", dataType = "TIMESTAMP", description = "变化前的属性值", ordinal = 2)
                }),
        @KLEventDefinition(code = Constant.KNOWLEDGEBASE_ITEM_UPDATE_EVENT, name = "知识条目更新事件",
                description = "知识条目删除时，触发该事件",
                category = EventCategory.EVENT, originType = OriginType.Builtin, eventType = EventType.ENTITY,
                fields = {
                        @KLFieldDefinition(code = "itemCode", name = "条目编码", dataType = "STRING", description = "删除条目的编码", ordinal = 1),
                        @KLFieldDefinition(code = "timestamp", name = "删除时间", dataType = "TIMESTAMP", description = "变化前的属性值", ordinal = 2)
                })
})
@KLDigitalTwin(code = "KnowledgeBase", name = "知识库", description = "知识库")
public class KnowledgeBase extends OrganizationModel {

        private static EmbeddingSearchService embeddingSearchService=null;

        private static final IgniteCacheAble igniteCacheAble;

        private static final ObjectMapper objectMapper;
//        private FileRepository online_file_repository;
//        private KnowledgeItem knowledgeItem;

        static {
                objectMapper = new ObjectMapper();
                objectMapper.registerModule(new JavaTimeModule());

                igniteCacheAble = SpringContextUtil.getBean(IgniteCacheAble.class);
        }
//        @Override
//        public void initializeEntity() throws Exception{
//                super.initializeEntity();
//                //TODO: initail the online FileRespority
//
//                String value = igniteCacheAble.getString(Convert.toStr("FileRepository"));
//                Map<String, Object> map = objectMapper.readValue(value, new TypeReference<>() {
//                });
//                TwinningDefinition twinningDefinition = objectMapper.convertValue(map.get("twin"), TwinningDefinition.class);
//                DigitalTwin online_file_repository = FileRepository.fromDocument(twinningDefinition);
//                online_file_repository.initializeProperties();
//                online_file_repository.initializeHandlers();
//                online_file_repository.initializeSubscriptions();
//
//
//
//        }

        /**
         * 清理entity
         * @throws Exception
         */
       @Override
        public void cleanupEntity() throws Exception {
                super.cleanupEntity();
//                if (null != online_file_repository) {
//                        online_file_repository.cleanupEntity();
//                }
        }

        //=========================内置服务===========================

        //1.新增知识//知识内容入库处理全流程，入参为
        @KLServiceDefinition(code = "gainKnowledge", name = "新增知识", description = "将指定文档加入知识库", category = CategoryType.KNOWLEDGEBASE, isAllowOverride = true)
        @KLServiceResult(code = "result", name = "新增结果", description = "知识入库全的结果", dataType = "NOTHING")
        public void gainKnowledge(
                @KLServiceParameter(code = "path", name = "文件", description = "待新增入库的文件路径", dataType = "STRING", extraInfos = {"isRequired:true"}) String filePath,
                @KLServiceParameter(code = "fileRepository", name = "文档库的编码", description = "新增把文件所在文档库的编码, 默认为当前知识库的内置文档库", dataType = "STRING") String fileRepository
        ) throws Exception {

                byte[] rawData = null;
                // 问一下 filePath是minio地址还是一个文件名称
                // filePath minio地址，需要从minio中拿文档库中存储的文档或者图片
                // 把文档或者图片 转成byte字节数组

//                if (StringUtils.isBlank(fileRepository)) {
//                        rawData = online_file_repository.getObject(filePath);
//                } else {
//                        DigitalTwin fileRespository = DigitalTwinManager.getInstance().getEntity(fileRepository);
//                        if (null == fileRespository) {
//                                throw new Exception("文档库未配置或不存在");
//                                //TODO: throw exception
//                        }
//                        rawData = ((FileRepository) fileRespository).getObject(filePath);
//                }

                if (null == rawData || rawData.length <= 0) {
                        throw new IllegalArgumentException("输入数据不能为空");
                        //TODO : throw exception
                }

                JSONObject settingInfo = setparam();
                if (!settingInfo.has("ChunkSet") || settingInfo.getJSONArray("ChunkSet").isEmpty()) {
                        throw StatusCodeException.error(StatusCode.E_NOT_FOUND, String.format("请先配置分块参数", ThreadLocalUtil.getEntityCode()));
                }
                JSONObject chunkSet = settingInfo.getJSONArray("ChunkSet").getJSONObject(0);

                String chunkType=chunkSet.getString("chunkType");
                int MAX_CHUNK_SIZE=chunkSet.getInt("MAX_CHUNK_SIZE");
                String GENERAL_IDENTIFIER=chunkSet.getString("GENERAL_IDENTIFIER");
                int OVERLAP_SIZE = chunkSet.getInt("OVERLAP_SIZE");
                String ParentMode = chunkSet.getString("ParentMode");
                int P_MAX = chunkSet.getInt("P_MAX");
                int C_MAX = chunkSet.getInt("C_MAX");
                String PARENT_IDENTIFIER = chunkSet.getString("PARENT_IDENTIFIER");
                String CHILD_IDENTIFIER = chunkSet.getString("CHILD_IDENTIFIER");
                int P_OVERLAP_SIZE = chunkSet.getInt("P_OVERLAP_SIZE");

                if (!settingInfo.has("TextPreprocessSet") || settingInfo.getJSONArray("TextPreprocessSet").isEmpty()) {
                        throw StatusCodeException.error(StatusCode.E_NOT_FOUND, String.format("请先配置文本预处理设置参数", ThreadLocalUtil.getEntityCode()));
                }
                JSONObject textPreprocessSet = settingInfo.getJSONArray("TextPreprocessSet").getJSONObject(0);

                if (!settingInfo.has("IndexSet") || settingInfo.getJSONArray("IndexSet").isEmpty()) {
                        throw StatusCodeException.error(StatusCode.E_NOT_FOUND, String.format("请先配置索引设置参数", ThreadLocalUtil.getEntityCode()));
                }
                JSONObject indexSet = settingInfo.getJSONArray("IndexSet").getJSONObject(0);
                String HighQualityEmbedding = indexSet.getString("highQualityEmbedding");
                if (!settingInfo.has("RetrievalSet") || settingInfo.getJSONArray("RetrievalSet").isEmpty()) {
                        throw StatusCodeException.error(StatusCode.E_NOT_FOUND, String.format("请先配置检索设置参数", ThreadLocalUtil.getEntityCode()));
                }
                JSONObject retrievalSet = settingInfo.getJSONArray("RetrievalSet").getJSONObject(0);
                String reRankModel = retrievalSet.getString("reRankModel");

                String tikaString= extractContentFromRawData(rawData); //2.通过tika 提取数据，
//                String tikaString="";
                DataSet dataSet = textSegmentationModel(tikaString,chunkType,MAX_CHUNK_SIZE,GENERAL_IDENTIFIER,OVERLAP_SIZE,ParentMode,P_MAX,C_MAX,PARENT_IDENTIFIER,CHILD_IDENTIFIER,P_OVERLAP_SIZE);//3.对解析后的文本分块
                //对分块结果进行向量化
                DataSet dataSet1 = embeddingModel(dataSet,HighQualityEmbedding);
                saveChunk(dataSet1,"chunkVector");
                //解析分块向量化后入库

        }

        //2.接收指定文档库、指定路径文件，返回提取文档内容
        @KLServiceDefinition(code = "gainFromString", name = "将指定的文本内容添加至知识库 ", description = "将指定的文本内容添加至知识库", category = CategoryType.KNOWLEDGEBASE, isAllowOverride = true)
        @KLServiceResult(code = "result", name = "新增结果", description = "知识入库全的结果", dataType = "NOTHING")
        public void gainFromString(
                @KLServiceParameter(code = "text", name = "文本内容", description = "待新增到知识库的文本", dataType = "STRING") String text) throws Exception {

                if (StringUtils.isBlank(text)) {
                        return;
                }

                JSONObject settingInfo = setparam();
                if (!settingInfo.has("ChunkSet") || settingInfo.getJSONArray("ChunkSet").isEmpty()) {
                        throw StatusCodeException.error(StatusCode.E_NOT_FOUND, String.format("请先配置分块参数", ThreadLocalUtil.getEntityCode()));
                }
                JSONObject chunkSet = settingInfo.getJSONArray("ChunkSet").getJSONObject(0);

                String chunkType=chunkSet.getString("chunkType");
                int MAX_CHUNK_SIZE=chunkSet.getInt("MAX_CHUNK_SIZE");
                String GENERAL_IDENTIFIER=chunkSet.getString("GENERAL_IDENTIFIER");
                int OVERLAP_SIZE = chunkSet.getInt("OVERLAP_SIZE");
                String ParentMode = chunkSet.getString("ParentMode");
                int P_MAX = chunkSet.getInt("P_MAX");
                int C_MAX = chunkSet.getInt("C_MAX");
                String PARENT_IDENTIFIER = chunkSet.getString("PARENT_IDENTIFIER");
                String CHILD_IDENTIFIER = chunkSet.getString("CHILD_IDENTIFIER");
                int P_OVERLAP_SIZE = chunkSet.getInt("P_OVERLAP_SIZE");

                if (!settingInfo.has("TextPreprocessSet") || settingInfo.getJSONArray("TextPreprocessSet").isEmpty()) {
                        throw StatusCodeException.error(StatusCode.E_NOT_FOUND, String.format("请先配置文本预处理设置参数", ThreadLocalUtil.getEntityCode()));
                }
                JSONObject textPreprocessSet = settingInfo.getJSONArray("TextPreprocessSet").getJSONObject(0);

                if (!settingInfo.has("IndexSet") || settingInfo.getJSONArray("IndexSet").isEmpty()) {
                        throw StatusCodeException.error(StatusCode.E_NOT_FOUND, String.format("请先配置索引设置参数", ThreadLocalUtil.getEntityCode()));
                }
                JSONObject indexSet = settingInfo.getJSONArray("IndexSet").getJSONObject(0);
                String highQualityEmbedding = indexSet.getString("highQualityEmbedding");
                if (!settingInfo.has("RetrievalSet") || settingInfo.getJSONArray("RetrievalSet").isEmpty()) {
                        throw StatusCodeException.error(StatusCode.E_NOT_FOUND, String.format("请先配置检索设置参数", ThreadLocalUtil.getEntityCode()));
                }
                JSONObject retrievalSet = settingInfo.getJSONArray("RetrievalSet").getJSONObject(0);
                String reRankModel = retrievalSet.getString("reRankModel");
                DataSet dataSet = textSegmentationModel(text,chunkType,MAX_CHUNK_SIZE,GENERAL_IDENTIFIER,OVERLAP_SIZE,ParentMode,P_MAX,C_MAX,PARENT_IDENTIFIER,CHILD_IDENTIFIER,P_OVERLAP_SIZE);//3.对解析后的文本分块
                //对分块结果进行向量化
                DataSet dataSet1 = embeddingModel(dataSet,highQualityEmbedding);
                saveChunk(dataSet1,"chunkVector");
        }
        //1.//接收指定文本内容（字节数组），返回提取文档内容【可重写】
        @KLServiceDefinition(code = "extractContentFromRawData", name = "内容提取", description = "接收指定文本内容（字节数组），返回提取文档内容", category = CategoryType.KNOWLEDGEBASE, isAllowOverride = true)
        @KLServiceResult(code = "result", name = "内容提取", description = "从指定文本内容（字节数组）提取出的内容", dataType = "STRING")
        public String extractContentFromRawData(
                @KLServiceParameter(code = "file", name = "文档原始内容", description = "文档原始内容", dataType = "BYTE_ARRAY") byte[] file) throws Exception {
                ExtractModel extractModel = new ExtractModel();
                String resultText = extractModel.extract(file);
                //解析完后 在这里将解析结果、路径等 存到 KnowledgeFullTextItem 知识全文条目吗？todo
                return resultText;
        }

        public JSONObject setparam(){
                LocalStoreInfo storeInfo = ThreadLocalUtil.getLocalStoreInfo();
                if (storeInfo == null) {
                    throw new StatusCodeException(StatusCode.E_LACK_PARAMS, "LocalStoreInfo is null");
                }
                DigitalTwinEntityConfig configuration = entityConfigMapper.getByEntityCode(storeInfo.getEntityCode());
                if (configuration == null || StringUtils.isBlank(configuration.getConfigInfo())) {
                    throw new StatusCodeException(StatusCode.E_INVALID_PARAM, "Configuration is null");
                }
                JSONObject settingInfo = new JSONObject(configuration.getConfigInfo());
                return settingInfo;
        }

        public void main(String[] args) throws Exception {
                String file= "D:/work/knowledge_base_system/src/main/java/org/example/knowledgebase/chunker/t.txt";
                byte[] files = Files.readAllBytes(Paths.get(file));
                gainKnowledge(file,"");
//                System.out.println(a);
        }
        //3.文档内容分块//返回结构按分段配置结构定义，分段配置参数可选，也用于客户端预览【可重写】
        @KLServiceDefinition(code = "textSegmentationModel", name = "文档内容分块", description = "接收指定文档库、指定路径文件，返回提取文档内容", category = CategoryType.KNOWLEDGEBASE, isAllowOverride = true)
        @KLServiceResult(code = "result", name = "文档内容分块", description = "文档内容分块", dataType = "DATASET")
        public DataSet textSegmentationModel(
                @KLServiceParameter(code = "text", name = "待分块文档", description = "待分块文档", dataType = "STRING", extraInfos = {"isRequired:false"}) String text,
                @KLServiceParameter(code = "chunkType", name = "分块模式", description = "分块模式", dataType = "STRING", extraInfos = {"isRequired:false"}) String chunkType,
                @KLServiceParameter(code = "MAX_CHUNK_SIZE", name = "通用模式分块最大长度", dataType = "INT", extraInfos = {"isRequired:false"}) Integer MAX_CHUNK_SIZE,
                @KLServiceParameter(code = "GENERAL_IDENTIFIER", name = "通用模式分块标识", dataType = "STRING", extraInfos = {"isRequired:false"}) String GENERAL_IDENTIFIER,
                @KLServiceParameter(code = "OVERLAP_SIZE", name = "OVERLAP_SIZE", dataType = "INT", extraInfos = {"isRequired:false"}) Integer OVERLAP_SIZE,
                @KLServiceParameter(code = "ParentMode", name = "父块模式", dataType = "STRING", extraInfos = {"isRequired:false"}) String ParentMode,
                @KLServiceParameter(code = "P_MAX", name = "父块最大长度", dataType = "INT", extraInfos = {"isRequired:false"}) Integer P_MAX,
                @KLServiceParameter(code = "C_MAX", name = "子块最大长度", dataType = "INT", extraInfos = {"isRequired:false"}) Integer C_MAX,
                @KLServiceParameter(code = "PARENT_IDENTIFIER", name = "父块标识符", dataType = "STRING", extraInfos = {"isRequired:false"}) String PARENT_IDENTIFIER,
                @KLServiceParameter(code = "CHILD_IDENTIFIER", name = "子块标识符", dataType = "STRING", extraInfos = {"isRequired:false"}) String CHILD_IDENTIFIER,
                @KLServiceParameter(code = "P_OVERLAP_SIZE", name = "P_OVERLAP_SIZE", dataType = "INT", extraInfos = {"isRequired:false"}) Integer P_OVERLAP_SIZE
        ) throws Exception {
                TextChuncks textChuncks=new TextChuncks();
                DataSet dataSet = textChuncks.chooseMode(text, chunkType, ParentMode, MAX_CHUNK_SIZE, GENERAL_IDENTIFIER,
                        OVERLAP_SIZE, C_MAX, P_MAX, PARENT_IDENTIFIER, CHILD_IDENTIFIER, P_OVERLAP_SIZE);//generalChunk
//                DataSet dataSet1 = embeddingModel(dataSet,"TextVectorizer");
                saveChunk(dataSet,"chunkVector");
                //分块完后，如果是父子模式分块，直接在这里将解析结果、路径等 存到 KnowledgeSectionItem 知识分段条目吗
                return dataSet;
        }
        //4.向量索引//按照分块结果，依照索引配置，将索引文本块转换成向量【可重写】  直接调用向量化模型
        @KLServiceDefinition(code = "embeddingModel", name = "文档内容分块", description = "接收指定文档库、指定路径文件，返回提取文档内容", category = CategoryType.KNOWLEDGEBASE, isAllowOverride = true)
        @KLServiceResult(code = "result", name = "文档内容分块", description = "文档内容分块", dataType = "DATASET")
        public DataSet embeddingModel(
                @KLServiceParameter(code = "DataSetChunks", name = "文档分块结果", description = "文档分块结果", dataType = "DATASET") DataSet dataSet,
                @KLServiceParameter(code = "HighQualityEmbedding", name = "嵌入模型的编码", description = "嵌入模型的编码", dataType = "STRING") String highQualityEmbedding
        ) throws Exception {
                //1.从配置信息中获取嵌入模型的编码 HighQualityEmbedding
                //2.获取嵌入模型实体
                DigitalTwin embeddingTwin = DigitalTwinManager.getInstance().getEntity(highQualityEmbedding);//"嵌入模型的编码"
                if (null == embeddingTwin) {
                        log.error("无法获取高质量嵌入模型的数字孪生实体。模型编码: {}", highQualityEmbedding);
                        throw new Exception("模型服务未正确配置或未启动");
                        //TODO:必要的校验
                }
                try {
                        TextVectorizer textVectorizer = (TextVectorizer) embeddingTwin;//new TextVectorizer();
                        for (KVCollection ochunk : dataSet.getData()) {
                                JSONObject chunk = (JSONObject) ochunk.getValue("json");
                                if (chunk.has("childChunks")) {
                                        JSONArray child_items = chunk.getJSONArray("childChunks");
                                        for (int i = 0; i <= child_items.length() - 1; i++) {
                                                JSONObject chunk_item = child_items.getJSONObject(i);
                                                List<String> chunk_text = new ArrayList<>();
                                                chunk_text.add(chunk_item.getString("text"));
                                                JSONObject vec = textVectorizer.vectorize(chunk_text);
                                                JSONObject embedding = vec.getJSONArray("data").getJSONObject(0);
                                                JSONArray e = embedding.getJSONArray("embedding");
                                                chunk_item.put("vectors", e);
                                        }
                                }
                        }
                        return dataSet;
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
        }

        public ColumnDefinition creatColumn(String tableName, String columnName, String columnType, Boolean isVector){
                ColumnDefinition cd=new ColumnDefinition();
                cd.setTableName(tableName);
                cd.setColumnName(columnName);
                cd.setColumnType(columnType);
                cd.setIsVector(isVector);
                return cd;
        }

        public ColumnValue setColumnValue(String columnName, Object columnValu, Boolean isVector){
                ColumnValue columnValue=new ColumnValue();
                columnValue.setColumnName(columnName);
                columnValue.setColumnValue(columnValu);
                columnValue.setIsVector(isVector);
                return columnValue;
        }
        //5.索引存储//按照检索配置，将向量索引、全文检索保存至manticore search，并建立与条目关系
        @KLServiceDefinition(code = "saveChunk", name = "块存储", description = "存储向量化块", category = CategoryType.KNOWLEDGEBASE)
        @KLServiceResult(code = "result", name = "向量化块", description = "向量化块", dataType = "NOTHING")
        public void saveChunk(
                @KLServiceParameter(code = "Save", name = "向量化块", description = "要保存的向量化块", dataType = "DATASET") DataSet dataSet,
                @KLServiceParameter(code = "tableName", name = "表名", description = "保存向量化块的表的表名", dataType = "STRING") String tableName
        ) throws Exception {
                //创建表
                try {
                        embeddingSearchService = SpringContextUtil.getBean(EmbeddingSearchService.class);
                        List<ColumnDefinition> columns = new ArrayList<>();
                        columns.add(creatColumn(tableName, "chunkText", "String", false));
//                        columns.add(creatColumn(tableName, "vector", "list<double>", true));
                        columns.add(creatColumn(tableName, "parentId", "int", false));
                        columns.add(creatColumn(tableName, "startOffset", "INT", false));
                        columns.add(creatColumn(tableName, "endOffset", "INT", false));

//                columns.add(creatColumn("chunkVector","chunkText","String",false));
                        List<ColumnValue> documentData = new ArrayList<>();
                        TableData tableData = new TableData();
                        tableData.setTableName("chunkVector");
                        embeddingSearchService.create(columns);
//                SqlResponse sqlResponse=embeddingSearchService.create(columns);
//                tableData.getDocumentData();
                        for (KVCollection ochunk : dataSet.getData()) {
                                JSONObject chunk = (JSONObject) ochunk.getValue("json");
                                if (chunk.has("childChunks")) {
                                        JSONArray child_items = chunk.getJSONArray("childChunks");
                                        for (int i = 0; i <= child_items.length() - 1; i++) {
                                                JSONObject chunk_item = child_items.getJSONObject(i);
                                                documentData.add(setColumnValue("chunkText", chunk_item.getString("text"), false));
//                                                documentData.add(setColumnValue("vector", chunk_item.getString("vectors"), true));
                                                documentData.add(setColumnValue("parentId", chunk_item.getString("text"), false));
                                                documentData.add(setColumnValue("startOffset", chunk_item.getInt("start"), false));
                                                documentData.add(setColumnValue("endOffset", chunk_item.getInt("end"), false));
                                        }
                                } else {
                                        documentData.add(setColumnValue("chunkText", chunk.getString("text"), false));
//                                        documentData.add(setColumnValue("vector", chunk.getString("vectors"), true));
                                        documentData.add(setColumnValue("parentId", chunk.getString("text"), false));
                                        documentData.add(setColumnValue("startOffset", chunk.getInt("start"), false));
                                        documentData.add(setColumnValue("endOffset", chunk.getInt("end"), false));
                                }
                            tableData.setDocumentData(documentData);
                            embeddingSearchService.insert(tableData);
                        }
//                        tableData.setDocumentData(documentData);
//                        embeddingSearchService.insert(tableData);
//                SuccessResponse successResponse = embeddingSearchService.insert(tableData);
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }

        }
        //6.召回重排//按照检索配置，对检索结果进行重排，返回TopK结果【可重写】，
        @KLServiceDefinition(code = "reRankerModel", name = "重排", description = "按照检索配置，对检索结果进行重排，返回TopK结果", category = CategoryType.KNOWLEDGEBASE, isAllowOverride = true)
        @KLServiceResult(code = "result", name = "重排序后的文本序列", description = "重排序后的文本序列", dataType = "DATASET")
        public DataSet reRankerModel(
                @KLServiceParameter(code = "String", name = "待分块文档", description = "待分块文档", dataType = "STRING") String query,
                @KLServiceParameter(code = "String", name = "待分块文档", description = "待分块文档", dataType = "STRING") String reRankModel,
                @KLServiceParameter(code = "String", name = "前K个结果", description = "前K个结果", dataType = "INT") int topK,
                @KLServiceParameter(code = "String", name = "待重排列表", description = "待重排的文本列表", dataType = "STRING") List<String> docs
        ) throws Exception {
                DigitalTwin embeddingTwin = DigitalTwinManager.getInstance().getEntity(reRankModel);//"嵌入模型的编码"
                if (null == embeddingTwin) {
                        log.error("无法获取高质量嵌入模型的数字孪生实体。模型编码: {}", reRankModel);
                        throw new Exception("模型服务未正确配置或未启动");
                        //TODO:必要的校验
                }
                try {
                        TextReRank textReRank = (TextReRank) embeddingTwin;//new TextVectorizer();
                        DataSet dataSet = textReRank.rerank(query, topK, docs);
                        return dataSet;
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
        }
        //6.知识召回//含可选参数【是否递归】
        @KLServiceDefinition(code = "retrieve", name = "知识召回", description = "从知识库检索出相关文本块列表", category = CategoryType.KNOWLEDGEBASE)
        @KLServiceResult(code = "result", name = "文本块列表", description = "文本块列表", dataType = "STRING_ARRAY")
        public void retrieve(
                @KLServiceParameter(code = "String", name = "查询文本", description = "查询文本", dataType = "STRING") String query,
                @KLServiceParameter(code = "isRecursive", name = "是否递归", description = "是否递归", dataType = "BOOLEAN") boolean isRecursive
        ) throws Exception {
                JSONObject RetrievalSet;
                //直接调用retrieve方法

        }
        //7.获取知识条目//含可选参数【是否递归】 //获取知识分块条目？
        @KLServiceDefinition(code = "getKnowledgeItem", name = "获取知识条目", description = "获取知识条目", category = CategoryType.KNOWLEDGEBASE)
        @KLServiceResult(code = "result", name = "文档内容分块", description = "文档内容分块", dataType = "NOTHING")
        public void getKnowledgeItem(
                @KLServiceParameter(code = "isRecursive", name = "是否递归", description = "是否递归", dataType = "BOOLEAN") boolean isRecursive
        ) throws Exception {
                DataSet dataSet =null;
                if(isRecursive) {
                        dataSet = this.getRelationEntityCode("REF_KnowledgeFullTextItem", "KnowledgeChunkItem", true, false);
                }
                else{
                        dataSet = this.getRelationEntityCode("REF_KnowledgeFullTextItem", "KnowledgeChunkItem", false, false);
                }
                dataSet.getData().getFirstRow().get("relationEntities");

                String relationTwinCode = "";
                DigitalTwin digitalTwin = DigitalTwinManager.getInstance().getEntity(relationTwinCode);
                Map<String, DigitalTwinProperty> propertyCollection = digitalTwin.getPropertyCollection();
                DigitalTwinProperty property = propertyCollection.get("PROP_KnowledgeFullTextItem");
                BaseAspectModel model = property.getAspectModel();

        }
        //8.获取文档列表//含可选参数【是否递归】，//获取KnowledgeFullTextItem知识全文条目？
        @KLServiceDefinition(code = "getDocList", name = "获取知识条目", description = "获取知识条目", category = CategoryType.KNOWLEDGEBASE)
        @KLServiceResult(code = "result", name = "文档内容分块", description = "文档内容分块", dataType = "NOTHING")
        public void getDocList(
                @KLServiceParameter(code = "isRecursive", name = "是否递归", description = "是否递归", dataType = "BOOLEAN") boolean isRecursive
        ) throws Exception {


        }
        //9.删除知识条目//参数支持多选，
        @KLServiceDefinition(code = "deleteKnowledgeItem", name = "获取知识条目", description = "获取知识条目", category = CategoryType.KNOWLEDGEBASE)
        @KLServiceResult(code = "result", name = "文档内容分块", description = "文档内容分块", dataType = "NOTHING")
        public void deleteKnowledgeItem(
                @KLServiceParameter(code = "RawText", name = "待分块文档", description = "待分块文档", dataType = "STRING") String rawText,
                @KLServiceParameter(code = "organizationId", name = "所属组织实体id", description = "所属组织实体id", dataType = "STRING") String organizationId
        ) throws Exception {
                //

        }
        //10.更新知识/接收指定文档库、指定路径文件 //更新 知识全文条目、知识分段条目、知识分块条目
        @KLServiceDefinition(code = "updateKnowledge", name = "更新知识", description = "更新知识/接收指定文档库、指定路径文件", category = CategoryType.KNOWLEDGEBASE)
        @KLServiceResult(code = "result", name = "更新知识", description = "更新知识", dataType = "NOTHING")
        public void updateKnowledge(
                @KLServiceParameter(code = "RawText", name = "待分块文档", description = "待分块文档", dataType = "STRING") String rawText,
                @KLServiceParameter(code = "organizationId", name = "所属组织实体id", description = "所属组织实体id", dataType = "STRING") String organizationId
        ) throws Exception {
                //

        }


}
