package com.zb.kl.kldtskeleton.skeleton;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.digest.MD5;
import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
//import com.manticoresearch.client.model.SearchQuery;
//import com.manticoresearch.client.model.SearchRequest;
//import com.manticoresearch.client.model.SearchResponse;
import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntity;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntityConfig;
import com.zb.kl.kldtmetadata.metadata.annotations.*;
import com.zb.kl.kldtmetadata.types.*;
import com.zb.kl.kldtmetadata.types.basictypes.BasicBoolean;
import com.zb.kl.kldtmetadata.types.basictypes.BasicString;
import com.zb.kl.kldtmetadata.types.basictypes.BasicTimestamp;
import com.zb.kl.kldtmetadata.types.basictypes.IBasicType;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtmetadata.utils.DataSetInstanceFactory;
import com.zb.kl.kldtppp.entity.dto.ColumnDefinition;
import com.zb.kl.kldtppp.entity.dto.ColumnValue;
import com.zb.kl.kldtppp.entity.dto.TableData;
import com.zb.kl.kldtppp.manticoresearch.EmbeddingSearchService;
import com.zb.kl.kldtskeleton.entity.LocalStoreInfo;
import com.zb.kl.kldtskeleton.managers.DigitalTwinManager;
import com.zb.kl.kldtskeleton.managers.ResourceManager;
import com.zb.kl.kldtskeleton.mapper.DigitalTwinEntityMapper;
import com.zb.kl.kldtskeleton.resource.entity.DigitalTwinEntityService;
import com.zb.kl.kldtskeleton.utils.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

import java.util.*;

@Slf4j
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
//内置配置项
@KLConfigurationTables(definitions = {
        @KLConfigurationTable(code = "processRule", name = "分段设置", description = "分段设置", multiRow = false, order = 1000, items = {
                @KLFieldDefinition(code = "mode", name = "分段方式", dataType = "STRING", description = "分段方式 (custom:通用; hierarchical:父子分段;)", ordinal = 1, extraInfos = {"isRequired:true", "defaultValue:custom"}),
                @KLFieldDefinition(code = "segmentationMaxTokens", name = "分段最大长度", dataType = "INT", description = "分段最大长度", ordinal = 2, extraInfos = {"isRequired:true", "defaultValue:500"}),
                @KLFieldDefinition(code = "segmentationSeparator", name = "分段标识符", dataType = "STRING", description = "分段标识符", ordinal = 3, extraInfos = {"isRequired:true", "defaultValue:\\n\\n"}),
                @KLFieldDefinition(code = "segmentationChunkOverlap", name = "分段重叠大小", dataType = "INT", description = "分段重叠大小", ordinal = 4, extraInfos = {"isRequired:true", "defaultValue:50"}),
                @KLFieldDefinition(code = "parentMode", name = "父块模式", dataType = "STRING", description = "父块作用上下文 (paragraph:段落; full-doc:全文;)", ordinal = 5, extraInfos = {"isRequired:true", "defaultValue:paragraph"}),
                @KLFieldDefinition(code = "subchunkSegmentationSeparator", name = "子块分段标识符", dataType = "STRING", description = "子块分段标识符", ordinal = 10, extraInfos = {"isRequired:true", "defaultValue:\\n"}),
                @KLFieldDefinition(code = "subchunkSegmentationMaxTokens", name = "子块分段最大长度", dataType = "INT", description = "子块分段最大长度", ordinal = 7, extraInfos = {"isRequired:true", "defaultValue:200"})
        }),
        @KLConfigurationTable(code = "preProcessingRules", name = "文本预处理规则", description = "文本预处理规则", hidden = false, multiRow = false, order = 1001, items = {
                @KLFieldDefinition(code = "removeExtraSpaces", name = "替换掉连续的空格、换行符和制表符", dataType = "BOOLEAN", description = "替换掉连续的空格、换行符和制表符", ordinal = 1, extraInfos = {"isRequired:true", "defaultValue:true"}),
                @KLFieldDefinition(code = "removeUrlsEmails", name = "删除所有URL和电子邮件地址", dataType = "BOOLEAN", description = "删除所有URL和电子邮件地址", ordinal = 2, extraInfos = {"isRequired:true", "defaultValue:false"})
        }),
        @KLConfigurationTable(code = "indexRule", name = "索引方式", description = "索引方式", hidden = false, multiRow = false, order = 1002, items = {
                @KLFieldDefinition(code = "indexingTechnique", name = "索引方式", dataType = "STRING", description = "索引方式 (high_quality:高质量<向量>; economy:经济<关键字>); 索引方式为\"经济\"时检索方式是\"倒排索引\", 实际用的也是\"全文检索\";", ordinal = 1, extraInfos = {"isRequired:true", "defaultValue:high_quality"}),
                @KLFieldDefinition(code = "embeddingModel", name = "高质量Embedding模型", dataType = "STRING", description = "高质量Embedding模型", ordinal = 2, extraInfos = {"isRequired:true", "defaultValue:bce-embedding-base_v1"})
        }),
        @KLConfigurationTable(code = "retrievalModel", name = "检索设置", description = "检索设置", hidden = false, multiRow = false, order = 1003, items = {
                @KLFieldDefinition(code = "searchMethod", name = "检索方式", dataType = "STRING", description = "检索方式 (semantic_search:向量; full_text_search:全文; hybrid_search:混合;)", ordinal = 1, extraInfos = {"isRequired:true", "defalutValue:semantic_search"}),
                @KLFieldDefinition(code = "reankingEnable", name = "Rerank模型开关", dataType = "BOOLEAN", description = "重排序模型开关; 当检索方式(searchMethod)为\"混合\"且此属性值为false时代表当前是\"权重设置\"; 重排序模型将根据候选文档列表与用户问题语义匹配度进行重新排序，从而改进语义排序的结果", ordinal = 2, extraInfos = {"isRequired:true", "defaultValue:true"}),
                @KLFieldDefinition(code = "topK", name = "topK", dataType = "INT", description = "top K; 范围:[1, 10]", ordinal = 3, extraInfos = {"isRequired:true", "defaultValue:3"}),
                @KLFieldDefinition(code = "scoreThresholdEnabled", name = "Score阈值开关", dataType = "BOOLEAN", description = "Score 阈值开关", ordinal = 3, extraInfos = {"isRequired:true", "defaultValue:false"}),
                @KLFieldDefinition(code = "scoreThreshold", name = "Score阈值", dataType = "FLOAT", description = "Score 阈值; 取值范围[0, 1]", ordinal = 4, extraInfos = {"isRequired:true", "defaultValue:0.5"}),
                @KLFieldDefinition(code = "vectorWeight", name = "语义", dataType = "FLOAT", description = "权重设置-语义; 取值范围[0, 1]; 仅混合检索模式有效，且与reRank模型互斥", ordinal = 5, extraInfos = {"isRequired:true", "defaultValue:0.7"}),
                @KLFieldDefinition(code = "keywordWeight", name = "关键词", dataType = "FLOAT", description = "权重设置-关键词; 取值范围[0, 1]; 仅混合检索模式有效，且与reRank模型互斥", ordinal = 5, extraInfos = {"isRequired:true", "defaultValue:0.7"}),
                @KLFieldDefinition(code = "rerankingModel", name = "Rerank模型", dataType = "STRING", description = "Rerank模型名称; 当前检索是Rerank模型时生效;", ordinal = 6, extraInfos = {"isRequired:true", "defaultValue:bge-reranker-base"})
        })
})
//内置属性
//文档列表<数据表>字段：文档名称、处理状态、路径、全文条目编码、创建日期、更新日期
@KLPropertyDefinitions(properties = {
        @KLPropertyDefinition(code = "PROP_KnowledgeBaseDocList", name = "文档列表", description = "文档列表", dataType = "ASPECT", aspectType = "数据表", extraInfos = {"isBuiltIn:true"}),
        @KLPropertyDefinition(code = "PROP_KnowledgeBaseUpdateRecord", name = "更新记录", description = "更新记录", dataType = "ASPECT", aspectType = "数据模型", extraInfos = {"isBuiltIn:true"}),
})
@KLPropertyBindings(properties = {
        @KLPropertyBinding(name = "PROP_KnowledgeBaseDocList", aspectId = "KnowledgeBaseDocListAspectModel", description = "文档列表", extraInfos = {"isBuiltIn:true"}),
        @KLPropertyBinding(name = "PROP_KnowledgeBaseUpdateRecord", aspectId = "KnowledgeBaseUpdateRecordAspectModel", description = "更新记录", extraInfos = {"isBuiltIn:true"})
})

//内置关系
@KLRelationDefinitions(relations = {
        @KLRelationDefinition(id = "Knowledge_relation", code = "Knowledge_relation", name = "属于", description = "知识条目实体属于某个知识库", linkType = LinkType.O2M,
                modelId = "KnowledgeItem", modelCode = "KnowledgeItem", modelName = "知识全文条目", modelType = ModelType.DigitalTwin,
                memberName = "本体属于某个组织", memberType = MemberType.Relation, relationshipType = RelationshipType.ASSOCIATION, sourceCode = "KnowledgeBase", sourceType = OriginType.Builtin),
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
                        @KLFieldDefinition(code = "startTime", name = "入库开始时间", dataType = "TIMESTAMP", description = "入库开始时间", ordinal = 3),
                        @KLFieldDefinition(code = "endTime", name = "入库结束时间", dataType = "TIMESTAMP", description = "入库结束时间", ordinal = 4),
                        @KLFieldDefinition(code = "resultsDescription", name = "入库结果说明", dataType = "STRING", description = "知识入库是否成功", ordinal = 5),
                }),
        @KLEventDefinition(code = Constant.KNOWLEDGEBASE_ITEM_CREATE_EVENT, name = "知识条目新增事件",
                description = "当知识条目变化时，系统将根据变化条件自动触发该事件",
                category = EventCategory.EVENT, originType = OriginType.Builtin, eventType = EventType.ENTITY,
                fields = {
                        @KLFieldDefinition(code = "itemCode", name = "条目编码", dataType = "STRING", description = "新增条目的编码", ordinal = 1),
                        @KLFieldDefinition(code = "timestamp", name = "新增时间", dataType = "TIMESTAMP", description = "新增条目编码的时间", ordinal = 2)
                }),
        @KLEventDefinition(code = Constant.KNOWLEDGEBASE_ITEM_DELETE_EVENT, name = "知识条目删除事件",
                description = "知识条目删除时，触发该事件",
                category = EventCategory.EVENT, originType = OriginType.Builtin, eventType = EventType.ENTITY,
                fields = {
                        @KLFieldDefinition(code = "itemCode", name = "条目编码", dataType = "STRING", description = "删除条目的编码", ordinal = 1),
                        @KLFieldDefinition(code = "timestamp", name = "删除时间", dataType = "TIMESTAMP", description = "删除条目编码的时间", ordinal = 2)
                }),
        @KLEventDefinition(code = Constant.KNOWLEDGEBASE_ITEM_UPDATE_EVENT, name = "知识条目更新事件",
                description = "知识条目更新时，触发该事件",
                category = EventCategory.EVENT, originType = OriginType.Builtin, eventType = EventType.ENTITY,
                fields = {
                        @KLFieldDefinition(code = "itemCode", name = "条目编码", dataType = "STRING", description = "跟新条目的编码", ordinal = 1),
                        @KLFieldDefinition(code = "timestamp", name = "更新时间", dataType = "TIMESTAMP", description = "更新条目编码的时间", ordinal = 2)
                })
})
@KLDigitalTwin(code = "KnowledgeBase", name = "知识库", description = "知识库")
public class KnowledgeBase extends OrganizationModel {
    public static final String FILE_REPOSITORY_BUCKET_NAME = "knowledge-base-file-repository";
    private static final MinioAble minioComponent = SpringContextUtil.getBean(MinioAble.class);
    private static EmbeddingSearchService embeddingSearchService = null;
    private static final DigitalTwinEntityMapper entityMapper;
    private static final ObjectMapper objectMapper;
    private static final String manticoreTableName = "chunkVector";
    private static TextReRank rerankModel = null;

    static {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        entityMapper = SpringContextUtil.getBean(DigitalTwinEntityMapper.class);
        rerankModel = new TextReRank();
//        rerankModel = SpringContextUtil.getBean(TextReRank.class);
    }
    @Override
    public void initializeEntity() throws Exception{
        super.initializeEntity();
    }

    /**
     * 清理entity
     *
     * @throws Exception
     */
    @Override
    public void cleanupEntity() throws Exception {
        super.cleanupEntity();
    }

    //=========================内置服务===========================

//    @KLServiceDefinition(code = "getObject", name = "文件字节数组", description = "获取文件字节数组。")
//    @KLServiceResult(code = "result", name = "执行结果", description = "文件字节数组", dataType = "BYTE_ARRAY")
    public byte[] getObject(
//            @KLServiceParameter(code = "filename", name = "文件名", description = "文件名；格式：[dir/]test.doc; 如：aaa/test.doc; ", dataType = "STRING", extraInfos = {"isRequired:true"})
            String filename) {
        InputStream inputStream = minioComponent.getObject(FILE_REPOSITORY_BUCKET_NAME, getFile(filename));
        try {
            return inputStream.readAllBytes();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    //1.新增知识//知识内容入库处理全流程，入参为
    @KLServiceDefinition(code = "gainKnowledge", name = "新增知识", description = "将指定文档加入知识库", category = CategoryType.KNOWLEDGEBASE)
    @KLServiceResult(code = "result", name = "新增结果", description = "知识入库全的结果", dataType = "NOTHING")
    public void gainKnowledge(
            @KLServiceParameter(code = "path", name = "文件路径", description = "待新增入库的文件路径", dataType = "STRING", extraInfos = {"isRequired:true"}) String filePath
    ) throws Exception {

        byte[] rawData = getObject(filePath);
        if (null == rawData || rawData.length <= 0) {
            throw new IllegalArgumentException("输入数据不能为空");
        }
        //知识入库开始时间
        long startTime = System.currentTimeMillis();
        // 1、先获取配置信息
        JSONObject settingInfo = setparam();
        if (!settingInfo.has("processRule") || settingInfo.getJSONObject("processRule").isEmpty()) {
            throw StatusCodeException.error(StatusCode.E_NOT_FOUND, String.format("请先配置分块参数", ThreadLocalUtil.getEntityCode()));
        }
        JSONObject chunkSet = settingInfo.getJSONObject("processRule");//.getJSONObject(0);
        String chunkType = chunkSet.getString("mode");
        int segmentationMaxTokens = chunkSet.getInt("segmentationMaxTokens");
        String segmentationSeparator = chunkSet.getString("segmentationSeparator");
        int segmentationChunkOverlap = chunkSet.getInt("segmentationChunkOverlap");
        String parentMode = chunkSet.getString("parentMode");
        int subchunkSegmentationMaxTokens = chunkSet.getInt("subchunkSegmentationMaxTokens");
        String subchunkSegmentationSeparator = chunkSet.getString("subchunkSegmentationSeparator");
        if (!settingInfo.has("preProcessingRules") || settingInfo.getJSONObject("preProcessingRules").isEmpty()) {
            throw StatusCodeException.error(StatusCode.E_NOT_FOUND, String.format("请先配置文本预处理设置参数", ThreadLocalUtil.getEntityCode()));
        }
        JSONObject textPreprocessSet = settingInfo.getJSONObject("preProcessingRules");//.getJSONObject(0);
        boolean replaceString = textPreprocessSet.getBoolean("removeExtraSpaces");
        boolean deleteString = textPreprocessSet.getBoolean("removeUrlsEmails");

        if (!settingInfo.has("indexRule") || settingInfo.getJSONObject("indexRule").isEmpty()) {
            throw StatusCodeException.error(StatusCode.E_NOT_FOUND, String.format("请先配置索引设置参数", ThreadLocalUtil.getEntityCode()));
        }
        JSONObject indexSet = settingInfo.getJSONObject("indexRule");//.getJSONObject(0);
        String HighQualityEmbedding = indexSet.getString("embeddingModel");
        String indexingTechnique = indexSet.getString("indexingTechnique");
        if (!settingInfo.has("retrievalModel") || settingInfo.getJSONObject("retrievalModel").isEmpty()) {
            throw StatusCodeException.error(StatusCode.E_NOT_FOUND, String.format("请先配置检索设置参数", ThreadLocalUtil.getEntityCode()));
        }
        JSONObject retrievalSet = settingInfo.getJSONObject("retrievalModel");//.getJSONObject(0);
        String reRankModel = retrievalSet.getString("reankingEnable");

        //2.通过tika 提取数据，
        String tikaString = extractContentFromRawData(rawData);
        //根据文件路径获取文件名
        File file = new File(filePath);
        String fileName = file.getName();
        //3.文本预处理
        tikaString = TextPreprocessSet(tikaString, replaceString, deleteString);
        //4.对解析后的文本分块
        DataSet dataSet = textSegmentationModel(tikaString, chunkType, segmentationMaxTokens, segmentationSeparator, segmentationChunkOverlap, parentMode, subchunkSegmentationSeparator, subchunkSegmentationMaxTokens);
        //        String randomUUID = UUID.randomUUID().toString();
        //        String entityCode = String.format("full_item_%s", randomUUID);
        //        String entityName = String.format("全文条目_%s", randomUUID);
        //5.fen块完后，把数据赋值到知识全文条目，并发送此事件
        String fullTextEntityCode = setValuesToKnowledgeFullTextItemAndEvent(tikaString, filePath, chunkType, segmentationMaxTokens, segmentationSeparator, segmentationChunkOverlap, parentMode, subchunkSegmentationSeparator, subchunkSegmentationMaxTokens, fileName);

        //6.对分块结果进行向量化
        //        DataSet dataSet1 = embeddingModel(dataSet, HighQualityEmbedding,"");
        //6.保存分块内容，到manticoresearch,直接存文本内容，它会通过列参数自动转换为向量
        //并将分块信息赋值到 知识分块条目属性和知识分段条目属性
        saveChunk(dataSet, manticoreTableName, fullTextEntityCode);

        //知识库保存完成 发送事件
        long endTime = System.currentTimeMillis();
        // 将文档信息保存到文档列表
        setValuesToKnowledgeBaseProperty("PROP_KnowledgeBaseDocList", chunkType, tikaString.length(), chunkSet, filePath, fullTextEntityCode, startTime, endTime, indexingTechnique,true, "可用");
        fireKnowledgeBaseEvent(null, Constant.KNOWLEDGEBASE_GAIN_COMPLETED_EVENT, fullTextEntityCode, true, startTime, endTime, "分块结果保存到了知识条目和向量数据库中了");
    }

    //文本预处理
    // 1.替换掉连续的空格、换行符和制表符
    // 2.删除所有URL和电子邮件地址
    public String TextPreprocessSet(String tikaString, boolean replaceString, boolean deleteString){
        if(replaceString){
            tikaString = tikaString.replaceAll("\\s+", " ");
            //\\s 匹配任何空白字符（空格、制表符、换行符等）
            //+ 表示匹配一个或多个前面的字符
        }
        if(deleteString){
            // 匹配常见的URL模式
            String urlPattern = "(https?|ftp)://[\\w\\-._~:/?#@!$&'()*+,;=]+";
            tikaString = tikaString.replaceAll(urlPattern, "").replaceAll("www\\.[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}", "");
            // 匹配电子邮件地址
            String emailPattern = "[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}";
            tikaString = tikaString.replaceAll(emailPattern, "");
        }
        return tikaString;
    }

    //2.接收指定文档库、指定路径文件，返回提取文档内容
    @KLServiceDefinition(code = "gainFromString", name = "将指定的文本内容添加至知识库 ", description = "将指定的文本内容添加至知识库", category = CategoryType.KNOWLEDGEBASE)
    @KLServiceResult(code = "result", name = "新增结果", description = "知识入库全的结果", dataType = "NOTHING")
    public void gainFromString(
            @KLServiceParameter(code = "text", name = "文本内容", description = "待新增到知识库的文本", dataType = "STRING") String text) throws Exception {
        //知识入库开始时间
        long startTime = System.currentTimeMillis();

        if (StringUtils.isBlank(text)) {
            return;
        }
        //1.获取配置参数信息
        JSONObject settingInfo = setparam();
        if (!settingInfo.has("processRule") || settingInfo.getJSONObject("processRule").isEmpty()) {
            throw StatusCodeException.error(StatusCode.E_NOT_FOUND, String.format("请先配置分块参数", ThreadLocalUtil.getEntityCode()));
        }
        JSONObject chunkSet = settingInfo.getJSONObject("processRule");//.getJSONObject(0);
        String chunkType = chunkSet.getString("mode");
        int segmentationMaxTokens = chunkSet.getInt("segmentationMaxTokens");
        String segmentationSeparator = chunkSet.getString("segmentationSeparator");
        int segmentationChunkOverlap = chunkSet.getInt("segmentationChunkOverlap");
        String parentMode = chunkSet.getString("parentMode");
        int subchunkSegmentationMaxTokens = chunkSet.getInt("subchunkSegmentationMaxTokens");
        String subchunkSegmentationSeparator = chunkSet.getString("subchunkSegmentationSeparator");
        if (!settingInfo.has("preProcessingRules") || settingInfo.getJSONObject("preProcessingRules").isEmpty()) {
            throw StatusCodeException.error(StatusCode.E_NOT_FOUND, String.format("请先配置文本预处理设置参数", ThreadLocalUtil.getEntityCode()));
        }
        JSONObject textPreprocessSet = settingInfo.getJSONObject("preProcessingRules");//.getJSONObject(0);
        boolean replaceString = textPreprocessSet.getBoolean("removeExtraSpaces");
        boolean deleteString = textPreprocessSet.getBoolean("removeUrlsEmails");

        if (!settingInfo.has("indexRule") || settingInfo.getJSONObject("indexRule").isEmpty()) {
            throw StatusCodeException.error(StatusCode.E_NOT_FOUND, String.format("请先配置索引设置参数", ThreadLocalUtil.getEntityCode()));
        }
        JSONObject indexSet = settingInfo.getJSONObject("indexRule");//.getJSONObject(0);
        String HighQualityEmbedding = indexSet.getString("embeddingModel");
        String indexingTechnique = indexSet.getString("indexingTechnique");
        if (!settingInfo.has("retrievalModel") || settingInfo.getJSONObject("retrievalModel").isEmpty()) {
            throw StatusCodeException.error(StatusCode.E_NOT_FOUND, String.format("请先配置检索设置参数", ThreadLocalUtil.getEntityCode()));
        }
        JSONObject retrievalSet = settingInfo.getJSONObject("retrievalModel");//.getJSONObject(0);
        String reRankModel = retrievalSet.getString("reankingEnable");
        //2.这里不需要通过tika提取数据，
//       String tikaString = extractContentFromRawData(rawData);
        //3.文本预处理
        String tikaString = TextPreprocessSet(text, replaceString, deleteString);
        //4.对解析后的文本分块
        DataSet dataSet = textSegmentationModel(tikaString, chunkType, segmentationMaxTokens, segmentationSeparator, segmentationChunkOverlap, parentMode, subchunkSegmentationSeparator, subchunkSegmentationMaxTokens);
        //5.fen块完后，把数据赋值到知识全文条目，并发送此事件
        // 计算文本的md5 作为文件名
        String textMd5 = SecureUtil.md5(tikaString);
        String fullTextEntityCode = setValuesToKnowledgeFullTextItemAndEvent(text, null, chunkType, segmentationMaxTokens, segmentationSeparator, segmentationChunkOverlap, parentMode, subchunkSegmentationSeparator, subchunkSegmentationMaxTokens, textMd5);

        //6.对分块结果进行向量化
//        DataSet dataSet1 = embeddingModel(dataSet, HighQualityEmbedding,"");
        //6.保存分块内容，到manticoresearch,直接存文本内容，它会通过列参数自动转换为向量
        // 并将分块信息赋值到 知识分块条目属性和知识分段条目属性
        saveChunk(dataSet, manticoreTableName, fullTextEntityCode);

        //知识库保存完成 发送事件
        long endTime = System.currentTimeMillis();
        setValuesToKnowledgeBaseProperty("PROP_KnowledgeBaseDocList", chunkType, tikaString.length(), chunkSet, textMd5, fullTextEntityCode, startTime, endTime, indexingTechnique,true, "可用");
        fireKnowledgeBaseEvent(null, Constant.KNOWLEDGEBASE_GAIN_COMPLETED_EVENT,fullTextEntityCode,true,startTime,endTime,"分块结果保存到了知识条目和向量数据库中了");
    }

    //1.//接收指定文本内容（字节数组），返回提取文档内容【可重写】
    @KLServiceDefinition(code = "extractContentFromRawData", name = "内容提取", description = "接收指定文本内容（字节数组），返回提取文档内容", category = CategoryType.KNOWLEDGEBASE)
    @KLServiceResult(code = "result", name = "内容提取", description = "从指定文本内容（字节数组）提取出的内容", dataType = "STRING")
    public String extractContentFromRawData(
            @KLServiceParameter(code = "file", name = "文档原始内容", description = "文档原始内容", dataType = "BYTE_ARRAY") byte[] file) throws Exception {
        ExtractModel extractModel = new ExtractModel();
        String resultText = extractModel.extract(file);
        return resultText;
    }

    public JSONObject setparam() {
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

    //创建实体
    public DigitalTwin creatEntity(String entityName, String entityCode, String twinCode, String organizationId, String abilityCode) throws Exception {
//        ThreadLocalUtil.hasAbilityCode();
//        LocalStoreInfo localStoreInfo = ThreadLocalUtil.getLocalStoreInfo();
//        String abilityCode = localStoreInfo.getAbilityCode();
//        DigitalTwinEntity entity = entityMapper.queryEntityByCode(localStoreInfo.getEntityCode());
//        String organizationId = entity.getOrganizationId();
        DigitalTwinEntityService entityService = (DigitalTwinEntityService) ResourceManager.getInstance().getEntity("DigitalTwinEntityService");
        entityService.addOrganizationEntity(entityName, entityCode, twinCode , twinCode,organizationId,null, abilityCode,2,null,null,null,null);
        DigitalTwin knowledgeFullTextItemTwin = DigitalTwinManager.getInstance().getEntity(twinCode);
        return knowledgeFullTextItemTwin;
    }

    //创建一个知识全文条目实体，并给属性赋值，然后发送事件
    public String setValuesToKnowledgeFullTextItemAndEvent(String text, String sourcePath, String chunkType, int segmentationMaxTokens, String segmentationSeparator, int segmentationChunkOverlap, String parentMode, String subchunkSegmentationSeparator, int subchunkSegmentationMaxTokens, String textMd5) throws Exception {

        LocalStoreInfo localStoreInfo = ThreadLocalUtil.getLocalStoreInfo().clone();
        String abilityCode = localStoreInfo.getAbilityCode();
        DigitalTwinEntity entity = entityMapper.queryEntityByCode(localStoreInfo.getEntityCode());
        String organizationId = entity.getOrganizationId();

//        String randomUUID = UUID.randomUUID().toString();
//        String entityCode = String.format("full_item_%s", randomUUID);
//        String entityName = String.format("全文条目_%s", randomUUID);

        String entityCode = String.format("full_item_%s", textMd5);
        String entityName = String.format("全文条目_%s", textMd5);

        DigitalTwin knowledgeFullTextItemTwin = creatEntity(entityName, entityCode, "KnowledgeFullTextItem", organizationId, abilityCode);
        DigitalTwin knowledgeItemTwin = creatEntity(entityName, entityCode, "KnowledgeItem", organizationId, abilityCode);
        if (null == knowledgeFullTextItemTwin & knowledgeItemTwin == null) {
            log.error("无法获取高质量嵌入模型的数字孪生实体。模型编码: KnowledgeFullTextItem");
            throw new Exception("模型服务未正确配置或未启动");
        }
        localStoreInfo.setTwinCode("KnowledgeFullTextItem").setEntityCode(entityCode).setEntityDataId(entityCode);//full_item_code 即entityCode
//        localStoreInfo.setTwinCode("KnowledgeItem").setEntityCode(entityCode).setEntityDataId(entityCode);
        try (DigitalEntityReserver ignored = new DigitalEntityReserver(localStoreInfo)) {
            KnowledgeFullTextItem knowledgeFullTextItem = (KnowledgeFullTextItem) knowledgeFullTextItemTwin;
            String propertyName="PROP_KnowledgeFullTextItem";
            JSONObject values= new JSONObject();
            values.put("itemCode", entityCode);
            values.put("content",text);
            values.put("startOffset",0);
            values.put("endOffset",text.length()-1);
            values.put("sourcePath",sourcePath);
            values.put("mode",chunkType);
            values.put("segmentationMaxTokens",segmentationMaxTokens);
            values.put("segmentationSeparator",segmentationSeparator);
            values.put("segmentationChunkOverlap",segmentationChunkOverlap);
            values.put("parentMode",parentMode);
            values.put("subchunkSegmentationMaxTokens", subchunkSegmentationMaxTokens);
            values.put("subchunkSegmentationSeparator",subchunkSegmentationSeparator);
            knowledgeFullTextItem.setPropertyValues("PROP_KnowledgeItem",values,entityCode);

//            int segmentationMaxTokens, String segmentationSeparator, int segmentationChunkOverlap, String parentMode, String subchunkSegmentationSeparator, int subchunkSegmentationMaxTokens,
            knowledgeFullTextItem.setPropertyValues(propertyName,values,entityCode);

            setRelationEntityCode("Knowledge_relation", "KnowledgeFullTextItem", entityCode);
            //todo
            fireKnowledgeBaseEvent(entityCode, Constant.KNOWLEDGEBASE_ITEM_CREATE_EVENT, null,false,0,0,null);
        }

        return entityCode;
    }

    //创建一个知识分段条目实体，并给属性赋值，然后发送事件
    public void setValuesToKnowledgeSectionItemAndEvent(JSONObject chunk, String entityCode, String entityNameSection, String fullTextEntityCode) throws Exception {
        LocalStoreInfo localStoreInfo = ThreadLocalUtil.getLocalStoreInfo();
        String abilityCode = localStoreInfo.getAbilityCode();
        DigitalTwinEntity entity = entityMapper.queryEntityByCode(localStoreInfo.getEntityCode());
        String organizationId = entity.getOrganizationId();
        DigitalTwin KnowledgeSectionItemTwin = creatEntity(entityNameSection, entityCode, "KnowledgeSectionItem", organizationId, abilityCode);
        if (null == KnowledgeSectionItemTwin) {
            log.error("无法获取高质量嵌入模型的数字孪生实体。模型编码: KnowledgeSectionItem");
            throw new Exception("模型服务未正确配置或未启动");
        }
        localStoreInfo.setTwinCode("KnowledgeSectionItem").setEntityCode(entityCode).setEntityDataId(entityCode);//full_item_code 即entityCode
        try (DigitalEntityReserver ignored1 = new DigitalEntityReserver(localStoreInfo)) {
            KnowledgeSectionItem knowledgeSectionItem = (KnowledgeSectionItem) KnowledgeSectionItemTwin;
            String propertyName = "PROP_KnowledgeSectionItem";
            JSONObject values = new JSONObject();
            values.put("itemCode", entityCode);
            values.put("content", chunk.getString("text"));
            values.put("startOffset", chunk.getInt("start"));
            values.put("endOffset", chunk.getInt("end"));
            values.put("fullTextCode", fullTextEntityCode);
            knowledgeSectionItem.setPropertyValues(propertyName, values, entityCode);
            knowledgeSectionItem.setPropertyValues("PROP_KnowledgeItem",values,entityCode);
            setRelationEntityCode("Knowledge_relation", "KnowledgeSectionItem", entityCode);
            knowledgeSectionItem.setRelationEntityCode("REF_Section_Belong_FullText","KnowledgeFullTextItem",fullTextEntityCode);
//            setRelationEntityCode("REF_FullText_Contain_Section", "KnowledgeSectionItem", fullTextEntityCode);
            fireKnowledgeBaseEvent(entityCode, Constant.KNOWLEDGEBASE_ITEM_CREATE_EVENT,null,false,0,0,null);
        }
    }

    public void setValuesToKnowledgeBaseProperty(String propName, String mode, int size,JSONObject config, String path, String knowledgeItemEntityCode, long createTime, long updateTime, String indexingTechnique, Boolean enableStatus, String status) throws Exception {
        String entityCode = ThreadLocalUtil.getEntityCode();
        String twinCode = ThreadLocalUtil.getTwinCode();
        DigitalTwin knowledgeBase = DigitalTwinManager.getInstance().getEntity(twinCode);
//        String propertyName = "PROP_KnowledgeChunkItem";
        JSONObject values = new JSONObject();
//        Map<String, DigitalTwinProperty> aa= knowledgeBase.getProperties();
//        System.out.println("///");

        // TODO 此name是文档名,修改
        values.put("name",propName);
        values.put("mode",mode);
        values.put("size",size);
        values.put("config", config);
        values.put("twinCode", "KnowledgeFullTextItem");
        values.put("path", path);
        values.put("entityCode", knowledgeItemEntityCode);
        values.put("createTime", createTime);
        values.put("updateTime", updateTime);
        values.put("uniqueId",StrUtil.uuid());
        values.put("indexingTechnique",indexingTechnique);
        values.put("enableStatus",enableStatus);
        values.put("status",status);
        List<JSONObject> dataJson = new ArrayList<>();
        dataJson.add(values);
//        knowledgeBase.setPropertyValues(propName, values, null);
        knowledgeBase.addDataTable(propName, dataJson);

    }

    //创建一个知识分块条目实体，并给属性赋值，然后发送事件
    public void setValuesToKnowledgeChunkItemAndEvent(JSONObject chunk_item, JSONObject chunk, String entityName, String entityCode, String parentId, String fullTextEntityCode , String sectionEntityCode) throws Exception {
        LocalStoreInfo newStoreInfo = ThreadLocalUtil.getLocalStoreInfo().clone();
        String abilityCode = newStoreInfo.getAbilityCode();
        DigitalTwinEntity entity = entityMapper.queryEntityByCode(newStoreInfo.getEntityCode());
        String organizationId = entity.getOrganizationId();
        DigitalTwin KnowledgeChunkItemTwin = creatEntity(entityName, entityCode, "KnowledgeChunkItem", organizationId, abilityCode);
        if (null == KnowledgeChunkItemTwin) {
            log.error("无法获取高质量嵌入模型的数字孪生实体。模型编码: KnowledgeChunkItem");
            throw new Exception("模型服务未正确配置或未启动");
        }
        newStoreInfo.setTwinCode("KnowledgeChunkItem").setEntityCode(entityCode).setEntityDataId(entityCode);//full_item_code 即entityCode
        try (DigitalEntityReserver ignored1 = new DigitalEntityReserver(newStoreInfo)) {
            KnowledgeChunkItem knowledgeChunkItem = (KnowledgeChunkItem) KnowledgeChunkItemTwin;
            String propertyName = "PROP_KnowledgeChunkItem";
            JSONObject values = new JSONObject();
            values.put("itemCode", entityCode);
            values.put("content", chunk.getString("text"));
            values.put("startOffset", chunk.getInt("start"));
            values.put("endOffset", chunk.getInt("end"));
            values.put("fullTextCode", fullTextEntityCode);
            if (StringUtils.isNoneBlank(sectionEntityCode)) {
                values.put("sectionCode", sectionEntityCode);
            }

            if(chunk_item !=null){
                values.put("content", chunk_item.getString("text"));
                values.put("startOffset", chunk_item.getInt("start"));
                values.put("endOffset", chunk_item.getInt("end"));
            }
            knowledgeChunkItem.setPropertyValues(propertyName, values, entityCode);//PROP_KnowledgeItem
            knowledgeChunkItem.setPropertyValues("PROP_KnowledgeItem", values, entityCode);
            setRelationEntityCode("Knowledge_relation", "KnowledgeChunkItem", entityCode);
            knowledgeChunkItem.setRelationEntityCode("REF_Chunk_Belong_FullText","KnowledgeFullTextItem",fullTextEntityCode);
            knowledgeChunkItem.setRelationEntityCode("REF_Chunk_Belong_Section","KnowledgeSectionItem",sectionEntityCode);
            fireKnowledgeBaseEvent(entityCode, Constant.KNOWLEDGEBASE_ITEM_CREATE_EVENT, null,false,0,0,null);
        }
    }

    /**
     * 3.文档内容分块//返回结构按分段配置结构定义，分段配置参数可选，也用于客户端预览【可重写】
     *
     * @return
     * @throws Exception
     */
    @KLServiceDefinition(code = "textSegmentationModel", name = "文档内容分块", description = "返回结构按分段配置结构定义，分段配置参数可选，也用于客户端预览", category = CategoryType.KNOWLEDGEBASE)
    @KLServiceResult(code = "result", name = "文档内容分块", description = "文档内容分块", dataType = "DATASET")
    public DataSet textSegmentationModel(
            @KLServiceParameter(code = "text", name = "待分块文档", description = "待分块文档", dataType = "STRING", extraInfos = {"isRequired:false"}) String text,
            @KLServiceParameter(code = "mode", name = "分段方式", dataType = "STRING", description = "分段方式 (custom:通用; hierarchical:父子分段;)", extraInfos = {"isRequired:true", "defaultValue:custom"})String chunkType,
            @KLServiceParameter(code = "segmentationMaxTokens", name = "分段最大长度", dataType = "INT", description = "分段最大长度", extraInfos = {"isRequired:true", "defaultValue:500"})Integer segmentationMaxTokens,
            @KLServiceParameter(code = "segmentationSeparator", name = "分段标识符", dataType = "STRING", description = "分段标识符", extraInfos = {"isRequired:true", "defaultValue:\\n\\n"})String segmentationSeparator,
            @KLServiceParameter(code = "segmentationChunkOverlap", name = "分段重叠大小", dataType = "INT", description = "分段重叠大小", extraInfos = {"isRequired:true", "defaultValue:50"})Integer segmentationChunkOverlap,
            @KLServiceParameter(code = "parentMode", name = "父块模式", dataType = "STRING", description = "父块作用上下文 (paragraph:段落; full-doc:全文;)",  extraInfos = {"isRequired:true", "defaultValue:paragraph"})String parentMode,
            @KLServiceParameter(code = "subchunkSegmentationSeparator", name = "子块分段标识符", dataType = "STRING", description = "子块分段标识符", extraInfos = {"isRequired:true", "defaultValue:\\n"})String subchunkSegmentationSeparator,
            @KLServiceParameter(code = "subchunkSegmentationMaxTokens", name = "子块分段最大长度", dataType = "INT", description = "子块分段最大长度", extraInfos = {"isRequired:true", "defaultValue:200"})Integer subchunkSegmentationMaxTokens
    ) throws Exception {
        long startTime = System.currentTimeMillis();
        TextChuncks textChuncks = new TextChuncks();
        String textMd5 = SecureUtil.md5(text);
        String enCode = setValuesToKnowledgeFullTextItemAndEvent(text, "qq", chunkType, segmentationMaxTokens, segmentationSeparator, segmentationChunkOverlap, parentMode, subchunkSegmentationSeparator, subchunkSegmentationMaxTokens, textMd5);
        long endTime = System.currentTimeMillis();
        JSONObject chunkSet = new JSONObject();
        chunkSet.put("mode", "custom");
        chunkSet.put("segmentationMaxTokens", 500);
        chunkSet.put("segmentationSeparator","\n\n");
        chunkSet.put("segmentationChunkOverlap",  50);
        chunkSet.put("parentMode", "custom");
        chunkSet.put("subchunkSegmentationSeparator","\n");
        chunkSet.put("subchunkSegmentationMaxTokens", 200);
        setValuesToKnowledgeBaseProperty("PROP_KnowledgeBaseDocList", chunkType, text.length(),chunkSet, "filahaa", enCode, startTime, endTime, "indexingTechniquettt",true, "可用");
//        setValuesToKnowledgeBaseProperty("PROP_KnowledgeBaseDocList", chunkType, text.length(),jj, " path" , enCode,startTime, endTime);
        DataSet dataSet = textChuncks.chooseMode(text, chunkType, segmentationMaxTokens, segmentationSeparator, segmentationChunkOverlap, parentMode, subchunkSegmentationSeparator, subchunkSegmentationMaxTokens);//generalChunk
        saveChunk(dataSet, manticoreTableName, enCode);
        return dataSet;
    }

    @KLServiceDefinition(code = "preview", name = "知识分块条目展示", description = "知识分块条目展示", category = CategoryType.KNOWLEDGEBASE)
    @KLServiceResult(code = "result", name = "文档内容分块", description = "文档内容分块", dataType = "JSON")
    public JSONObject preview(
            @KLServiceParameter(code = "text", name = "待分块文档", description = "待分块文档", dataType = "STRING", extraInfos = {"isRequired:false"}) String text,
            @KLServiceParameter(code = "mode", name = "分段方式", dataType = "STRING", description = "分段方式 (custom:通用; hierarchical:父子分段;)", extraInfos = {"isRequired:true", "defaultValue:custom"})String chunkType,
            @KLServiceParameter(code = "segmentationMaxTokens", name = "分段最大长度", dataType = "INT", description = "分段最大长度", extraInfos = {"isRequired:true", "defaultValue:500"})Integer segmentationMaxTokens,
            @KLServiceParameter(code = "segmentationSeparator", name = "分段标识符", dataType = "STRING", description = "分段标识符", extraInfos = {"isRequired:true", "defaultValue:\\n\\n"})String segmentationSeparator,
            @KLServiceParameter(code = "segmentationChunkOverlap", name = "分段重叠大小", dataType = "INT", description = "分段重叠大小", extraInfos = {"isRequired:true", "defaultValue:50"})Integer segmentationChunkOverlap,
            @KLServiceParameter(code = "parentMode", name = "父块模式", dataType = "STRING", description = "父块作用上下文 (paragraph:段落; full-doc:全文;)",  extraInfos = {"isRequired:true", "defaultValue:paragraph"})String parentMode,
            @KLServiceParameter(code = "subchunkSegmentationSeparator", name = "子块分段标识符", dataType = "STRING", description = "子块分段标识符", extraInfos = {"isRequired:true", "defaultValue:\\n"})String subchunkSegmentationSeparator,
            @KLServiceParameter(code = "subchunkSegmentationMaxTokens", name = "子块分段最大长度", dataType = "INT", description = "子块分段最大长度", extraInfos = {"isRequired:true", "defaultValue:200"})Integer subchunkSegmentationMaxTokens

    ) throws Exception {
        JSONObject result = new JSONObject();
        TextChuncks textChuncks = new TextChuncks();
        DataSet dataSet = textChuncks.chooseMode(text, chunkType, segmentationMaxTokens, segmentationSeparator, segmentationChunkOverlap, parentMode, subchunkSegmentationSeparator, subchunkSegmentationMaxTokens);//generalChunk
        List<JSONObject> previewListJson = new ArrayList<>();
        for (KVCollection ochunk : dataSet.getData()) {
            JSONObject chunk = (JSONObject) ochunk.getValue("json");
            JSONObject onePreview = new JSONObject();
            onePreview.put("content",chunk.getString("text"));
            List<String> child_chunks=new ArrayList<>();
            if (chunk.has("childChunks")) {
                JSONArray child_items = chunk.getJSONArray("childChunks");
                for (int i = 0; i <= child_items.length() - 1; i++) {
                    JSONObject chunk_item = child_items.getJSONObject(i);
                    child_chunks.add(chunk_item.getString("text"));
                }
            }
            onePreview.put("child_chunks",child_chunks);
            previewListJson.add(onePreview);
        }
        result.put("total_segments",previewListJson.size());
        result.put("preview",previewListJson);
//        result.put("qa_preview",null);
        return result;
    }
    //4.向量索引//按照分块结果，依照索引配置，将索引文本块转换成向量【可重写】  直接调用向量化模型
    @KLServiceDefinition(code = "embeddingModel", name = "文档内容分块", description = "接收指定文档库、指定路径文件，返回提取文档内容", category = CategoryType.KNOWLEDGEBASE)
    @KLServiceResult(code = "result", name = "文档内容分块", description = "文档内容分块", dataType = "DATASET")
    public DataSet embeddingModel(
            @KLServiceParameter(code = "dataSetChunks", name = "文档分块结果", description = "文档分块结果", dataType = "DATASET") DataSet dataSet,
            @KLServiceParameter(code = "highQualityEmbedding", name = "嵌入模型的编码", description = "嵌入模型的编码", dataType = "STRING") String highQualityEmbedding,
            @KLServiceParameter(code = "entityCode", name = "实体code", description = "实体code", dataType = "STRING") String entityCode
    ) throws Exception {
        //1.从配置信息中获取嵌入模型的编码 HighQualityEmbedding
        //2.获取嵌入模型实体
        DigitalTwin embeddingTwin = DigitalTwinManager.getInstance().getEntity(highQualityEmbedding);//"嵌入模型的编码"
        if (null == embeddingTwin) {
            log.error("无法获取高质量嵌入模型的数字孪生实体。模型编码: {}", highQualityEmbedding);
            throw new Exception("模型服务未正确配置或未启动");
        }
        LocalStoreInfo newStoreInfo = ThreadLocalUtil.getLocalStoreInfo().clone();
        newStoreInfo.setTwinCode(highQualityEmbedding);
        newStoreInfo.setEntityCode(entityCode);
        newStoreInfo.setEntityDataId(entityCode);
        try (DigitalEntityReserver ignored = new DigitalEntityReserver(newStoreInfo)) {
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
                else{
                    List<String> chunk_text = new ArrayList<>();
                    chunk_text.add(chunk.getString("text"));
                    JSONObject vec = textVectorizer.vectorize(chunk_text);
                    JSONObject embedding = vec.getJSONArray("data").getJSONObject(0);
                    JSONArray e = embedding.getJSONArray("embedding");
                    chunk.put("vectors", e);
                }
            }
            return dataSet;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public ColumnDefinition creatColumn(String tableName, String columnName, String columnType, Boolean isVector) {
        ColumnDefinition cd = new ColumnDefinition();
        cd.setTableName(tableName);
        cd.setColumnName(columnName);
        cd.setColumnType(columnType);
        cd.setIsVector(isVector);
        return cd;
    }

    public ColumnValue setColumnValue(String columnName, Object columnValu, Boolean isVector) {
        ColumnValue columnValue = new ColumnValue();
        columnValue.setColumnName(columnName);
        columnValue.setColumnValue(columnValu);
        columnValue.setIsVector(isVector);
        return columnValue;
    }


    //5.索引存储//按照检索配置，将向量索引、全文检索保存至manticore search，并建立与条目关系
    //保存块信息到 manticore、知识分块条目属性、知识分段条目属性
    @KLServiceDefinition(code = "saveChunk", name = "块存储", description = "存储向量化块", category = CategoryType.KNOWLEDGEBASE )
    @KLServiceResult(code = "result", name = "向量化块", description = "向量化块", dataType = "NOTHING")
    public void saveChunk(
            @KLServiceParameter(code = "chunksDataSet", name = "向量化块", description = "要保存的向量化块", dataType = "DATASET" ) DataSet dataSet,
            @KLServiceParameter(code = "tableName", name = "表名", description = "保存向量化块的表的表名", dataType = "STRING") String tableName,
            @KLServiceParameter(code = "fullTextEntityCode", name = "表名", description = "保存向量化块的表的表名", dataType = "STRING") String fullTextEntityCode
    ) throws Exception {
        LocalStoreInfo localStoreInfo = ThreadLocalUtil.getLocalStoreInfo().clone();
        String abilityCode = localStoreInfo.getAbilityCode();
//        DigitalTwinEntity entity = entityMapper.queryEntityByCode(localStoreInfo.getEntityCode());
//        String organizationId = entity.getOrganizationId();
        long startTime = System.currentTimeMillis();
        String fileName=List.of(fullTextEntityCode.split("_")).get(2);
        try (DigitalEntityReserver ignored = new DigitalEntityReserver(localStoreInfo)) {
            embeddingSearchService = SpringContextUtil.getBean(EmbeddingSearchService.class);
            List<ColumnDefinition> columns = new ArrayList<>();
            columns.add(creatColumn(tableName,"code","String",false));
            columns.add(creatColumn(tableName, "chunkText", "String", false));
            columns.add(creatColumn(tableName, "vector", "float_vector", true));
            columns.add(creatColumn(tableName, "startOffset", "INT", false));
            columns.add(creatColumn(tableName, "endOffset", "INT", false));
            columns.add(creatColumn(tableName, "fullTextEntityCode", "STRING", false));
            columns.add(creatColumn(tableName, "sectionEntityCode", "STRING", false));
            embeddingSearchService.create(columns);
            TableData tableData = new TableData();
            tableData.setTableName(tableName);
            for (KVCollection ochunk : dataSet.getData()) {
                JSONObject chunk = (JSONObject) ochunk.getValue("json");
                if (chunk.has("childChunks")) {
                    JSONArray child_items = chunk.getJSONArray("childChunks");
//                  //给知识分段条目属性赋值

//                    String randomUUID = UUID.randomUUID().toString();
                    String entityCodeSection = String.format("section_item_%s", fileName);
                    String entityNameSection = String.format("分段条目_%s", fileName);

                    //创建一个知识分段条目，并给属性赋值，然后发送事件
                    setValuesToKnowledgeSectionItemAndEvent(chunk, entityCodeSection, entityNameSection,fullTextEntityCode);
                    for (int i = 0; i <= child_items.length() - 1; i++) {
                        List<ColumnValue> documentData = new ArrayList<>();
                        JSONObject chunk_item = child_items.getJSONObject(i);
//                        String randomUUIDChunk = UUID.randomUUID().toString();
                        String entityCode = String.format("chunk_item_%s", fileName);
                        String entityName = String.format("分块条目_%s", fileName);
                        //把父子分块子块存到知识分块条目属性中
                        setValuesToKnowledgeChunkItemAndEvent(chunk_item, chunk, entityName, entityCode, chunk.getString("id"), fullTextEntityCode, entityCodeSection);
                        // 将父子分块子块信息存到manticore里面
                        documentData.add(setColumnValue("code",entityCode,false));
                        documentData.add(setColumnValue("chunkText", chunk_item.getString("text"), false));
                        documentData.add(setColumnValue("vector", chunk_item.getString("text"), true));
                        documentData.add(setColumnValue("startOffset", chunk_item.getInt("start"), false));
                        documentData.add(setColumnValue("endOffset", chunk_item.getInt("end"), false));
                        documentData.add(setColumnValue("fullTextEntityCode", fullTextEntityCode, false));
                        documentData.add(setColumnValue("sectionEntityCode", entityCodeSection, false));
                        tableData.setDocumentData(documentData);
                        embeddingSearchService.insert(tableData);
                    }
                } else {
//                    String randomUUIDChunk = UUID.randomUUID().toString();
                    String entityCode = String.format("chunk_item_%s", fileName);
                    String entityName = String.format("分块条目_%s", fileName);
                    //把父子分块子块存到知识分块条目属性中
                    setValuesToKnowledgeChunkItemAndEvent(null, chunk, entityName, entityCode, chunk.getString("id"), fullTextEntityCode, null);
                    List<ColumnValue> documentData = new ArrayList<>();
                    documentData.add(setColumnValue("code",entityCode,false));
                    documentData.add(setColumnValue("chunkText", chunk.getString("text"), false));
                    documentData.add(setColumnValue("vector", chunk.getString("text"), true));
                    documentData.add(setColumnValue("startOffset", chunk.getInt("start"), false));
                    documentData.add(setColumnValue("endOffset", chunk.getInt("end"), false));
                    documentData.add(setColumnValue("fullTextEntityCode", fullTextEntityCode, false));
                    documentData.add(setColumnValue("sectionEntityCode", " ", false));
                    tableData.setDocumentData(documentData);
                    embeddingSearchService.insert(tableData);
                }
            }

        } catch (JSONException e) {
            throw new RuntimeException(e);
        }

    }

    public void fireKnowledgeBaseEvent(String entityCode, String event, String fileCode, boolean isSuccess, long startTime, long endTime, String resultsDescription) throws Exception {
        DataSet dataSet_event = DataSetInstanceFactory.createDataSetFromDataSchema(event);
        KVCollection result=new KVCollection();
        if(event.equals(Constant.KNOWLEDGEBASE_GAIN_COMPLETED_EVENT)){
            result.put("fileCode", new BasicString(fileCode));
            result.put("isSuccess", new BasicBoolean(isSuccess));
            result.put("startTime", new BasicTimestamp(startTime));
            result.put("endTime", new BasicTimestamp(endTime));
            result.put("resultsDescription", new BasicString(entityCode));
        }else {
            result.put("itemCode", new BasicString(entityCode));
            result.put("timestamp", new BasicTimestamp(System.currentTimeMillis()));
        }
        dataSet_event.addRow(result);
        fireEvent(event, DateTime.of(new Date().getTime()),dataSet_event);
    }

    //6.召回重排//按照检索配置，对检索结果进行重排，返回TopK结果【可重写】，
    @KLServiceDefinition(code = "reRankerModel", name = "重排", description = "按照检索配置，对检索结果进行重排，返回TopK结果", category = CategoryType.KNOWLEDGEBASE)
    @KLServiceResult(code = "result", name = "重排序后的文本序列", description = "重排序后的文本序列", dataType = "DATASET")
    public DataSet reRankerModel(
            @KLServiceParameter(code = "query", name = "查询文本", description = "查询文本", dataType = "STRING") String query,
            @KLServiceParameter(code = "reRankModelName", name = "重排序模型名称", description = "重排序模型名称", dataType = "STRING") String reRankModel,
            @KLServiceParameter(code = "topK", name = "前K个结果", description = "前K个结果", dataType = "INT") Integer topK,
            @KLServiceParameter(code = "docs", name = "待重排列表", description = "待重排的文本列表", dataType = "JSON_ARRAY") JSONArray docs
    ) throws Exception {
//        LocalStoreInfo localStoreInfo = ThreadLocalUtil.getLocalStoreInfo().clone();
//        String abilityCode = localStoreInfo.getAbilityCode();
//        DigitalTwinEntity entity = entityMapper.queryEntityByCode(localStoreInfo.getEntityCode());
//        String organizationId = entity.getOrganizationId();
//        DigitalTwinEntityService entityService = (DigitalTwinEntityService) ResourceManager.getInstance().getEntity("DigitalTwinEntityService");
//        entityService.addOrganizationEntity("重排模型", "reRankModel", "TextReRank" , "TextReRank",organizationId,null, abilityCode,2,null,null,null,null);
//        DigitalTwin embeddingTwin = DigitalTwinManager.getInstance().getEntity("TextReRank");//"嵌入模型的编码"

//        if (null == embeddingTwin) {
//            log.error("无法获取高质量嵌入模型的数字孪生实体。模型编码: {}", reRankModel);
//            throw new Exception("模型服务未正确配置或未启动");
//        }
        try {
//            TextReRank textReRank = (TextReRank) embeddingTwin;//new TextVectorizer();
//            reRankModel = "bge-reranker-base";
            String modelPath = "D:/work/knowledge_base_system/rerank_models/"+reRankModel+"/onnx/model.onnx";
            String tokenizerPath = "D:/work/knowledge_base_system/rerank_models/"+reRankModel+"/tokenizer.json";
            rerankModel.initialize(modelPath,tokenizerPath,reRankModel);
            DataSet dataSet = rerankModel.rerank(query, topK, docs);
//            textReRank.initialize(modelPath,tokenizerPath,reRankModel);
//            DataSet dataSet = textReRank.rerank(query, topK, docs);
            return dataSet;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    //6.知识召回//含可选参数【是否递归】 TODO
    @KLServiceDefinition(code = "retrieve", name = "知识召回", description = "从知识库检索出相关文本块列表", category = CategoryType.KNOWLEDGEBASE)
    @KLServiceResult(code = "result", name = "文本块列表", description = "文本块列表", dataType = "STRING_ARRAY")
    public DataSet retrieve(
            @KLServiceParameter(code = "query", name = "查询文本", description = "查询文本", dataType = "STRING") String query,
            @KLServiceParameter(code = "isRecursive", name = "是否递归", description = "是否递归", dataType = "BOOLEAN") Boolean isRecursive
    ) throws Exception {
        JSONObject RetrievalSet;
        LocalStoreInfo localStoreInfo = ThreadLocalUtil.getLocalStoreInfo().clone();
        String abilityCode = localStoreInfo.getAbilityCode();
//        DigitalTwinEntity entity = entityMapper.queryEntityByCode(localStoreInfo.getEntityCode());
//        String organizationId = entity.getOrganizationId();
        long startTime = System.currentTimeMillis();
        String indexingTechnique = "high_quality";//,索引方式 (high_quality:高质量<向量>; economy:经济<关键字>)
        try (DigitalEntityReserver ignored = new DigitalEntityReserver(localStoreInfo)) {
            embeddingSearchService = SpringContextUtil.getBean(EmbeddingSearchService.class);
            Object obj = null;// embeddingSearchService.search(2,query,"vector","chunkvector");
            if (indexingTechnique.equals("high_quality")){
                obj = embeddingSearchService.search(2,query,"vector","chunkvector");
            }else{
                Map<String, Object> map = new HashMap<>();
                map.put("chunkText", query);
                obj = embeddingSearchService.preciseSearch(map, "chunktext", 0, 10);
            }

//            Map<String,Object> map = new HashMap<>();
//            map.put("chunktext","query");
//            SearchQuery searchQuery = new SearchQuery();
//            searchQuery.matchAll(map);
//            System.out.println(searchQuery);
//            SearchResponse resp = null;
//            try{
//                SearchRequest req = new SearchRequest()
//                        .table("chunkvector").query(searchQuery);
//                resp = searchApi.search(resp);
//                System.out.println(resp);
//            }catch (Exception e){
//                throw new RuntimeException(e);
//            }

            JSONObject object = new JSONObject( obj);
            if(object.has("hits")){
                object = object.getJSONObject("hits");
                JSONArray hits = object.getJSONArray("hits");
                JSONArray result_hits = new JSONArray();
                Set<String> sectionentitycodeSet = new HashSet<>();
                for (int i = 0; i < hits.length(); i++) {
                    JSONObject hit = hits.getJSONObject(i);
                    JSONObject result = new JSONObject();
                    JSONObject source = hit.getJSONObject("source");
                    String sectionItemSectionentitycode = source.getString("sectionentitycode");
                    if (sectionItemSectionentitycode == " ") {
                        result.put("chunktext", source.getString("chunktext"));
                        result.put("startoffset", source.getInt("startoffset"));
                        result.put("endoffset", source.getInt("endoffset"));
                        result.put("code", source.getString("code"));
                        result.put("fulltextentitycode", source.getString("fulltextentitycode"));
                        result_hits.put(i, result);
                    }
                    else{
                        sectionentitycodeSet.add(sectionItemSectionentitycode);
                    }
                }

                if( sectionentitycodeSet != null){
                    for(String sectionentitycode : sectionentitycodeSet){
                        JSONObject result = new JSONObject();
                        DigitalTwinEntity sectionItemSectionentity = entityMapper.queryEntityByCode(sectionentitycode);
                        DigitalTwin KnowledgeSectionItemTwin = DigitalTwinManager.getInstance().getEntity("KnowledgeSectionItem");
                        LocalStoreInfo localStoreInfo1 = LocalStoreInfo.builder()
                                .twinCode("KnowledgeSectionItem")
                                .entityCode(sectionentitycode)
                                .serviceCode("getAspectValues")
                                .abilityCode(abilityCode).build();
                        try (DigitalEntityReserver ignored1 = new DigitalEntityReserver(localStoreInfo1)) {
                            KnowledgeSectionItem knowledgeSectionItem = (KnowledgeSectionItem) KnowledgeSectionItemTwin;
                            KVCollection kvCollection = new KVCollection();//"PROP_KnowledgeSectionItem"
                            kvCollection.put("propertyName",new BasicString("PROP_KnowledgeSectionItem"));
                            kvCollection.put("aspectPropertyNames", new BasicString("fullTextCode"));
                            Object getAspectValues = knowledgeSectionItem.executeService("getAspectValues", kvCollection);
                            KVCollection kvCollection1 = new KVCollection();//"PROP_KnowledgeSectionItem"
                            kvCollection1.put("propertyName",new BasicString("PROP_KnowledgeItem"));
                            kvCollection1.put("aspectPropertyNames", new BasicString("itemCode,content,startOffset,endOffset"));
                            Object getAspectValues1 = knowledgeSectionItem.executeService("getAspectValues", kvCollection1);
                            //itemCode,content,startOffset,endOffset,fullTextCode   KnowledgeSectionItemAspectModel,KnowledgeItemAspectModel
                            System.out.println("//" + JSON.toJSONString(getAspectValues1));

                        }

                    }
//                    chunkJsons.add(source);
//                    result.put("")
//                    chunks.add(source.getString("chunktext"));

                }
                DataSet rankResult= reRankerModel(query,"bge-reranker-base",result_hits.length(),result_hits);
                System.out.println("aaa");
                return rankResult;
            }

        }
        return null;
    }

    //7.获取知识条目//含可选参数【是否递归】 //一个知识库下会有子知识库，子知识库下还有知识库，每个知识库有一个知识全文条目，多个知识分段条目，多个知识分块条目。
    @KLServiceDefinition(code = "getKnowledgeItem", name = "获取知识条目", description = "获取知识条目", category = CategoryType.KNOWLEDGEBASE)
    @KLServiceResult(code = "result", name = "获取知识条目", description = "获取知识条目", dataType = "DATASET")
    public DataSet getKnowledgeItem(
            @KLServiceParameter(code = "isRecursive", name = "是否递归", description = "是否递归", dataType = "BOOLEAN") Boolean isRecursive
    ) throws Exception {
        DataSet dataSet = null;//todo
        if (isRecursive) {
            dataSet = this.getRelationEntityCode("Knowledge_relation", "KnowledgeChunkItem", true, false);
        } else {
            dataSet = this.getRelationEntityCode("Knowledge_relation", "KnowledgeChunkItem", false, false);
        }
        DigitalTwinEntityService entityService = (DigitalTwinEntityService) ResourceManager.getInstance().getEntity("DigitalTwinEntityService");
//        entityService.getEntityByTwinCode(,"chunk_item_1818c9b8-22fe-4ca5-b089-4718101783dd");
//        DigitalTwinEntityMapper digitalTwinEntityMapper = SpringContextUtil.getBean(DigitalTwinEntityMapper.class);
        DigitalTwinEntity twinEntity = entityMapper.queryEntityByCode("chunk_item_1818c9b8-22fe-4ca5-b089-4718101783dd");
        return dataSet;
    }

    //9.删除知识条目//参数支持多选，
    @KLServiceDefinition(code = "deleteKnowledgeItem", name = "删除知识条目", description = "删除知识条目", category = CategoryType.KNOWLEDGEBASE)
    @KLServiceResult(code = "result", name = "删除知识条目", description = "删除知识条目", dataType = "NOTHING")
    public void deleteKnowledgeItem(
            @KLServiceParameter(code = "entityCodes", name = "entityCodes", description = "entityCodes", dataType = "STRING") String entityCodes
    ) throws Exception {
        //根据entityCodes 删除实体，然后发送删除事件   调用的这个方法是批量删除实体，entityCodes 中每个entityCode之间用逗号隔开。
        DigitalTwinEntityService entityService = (DigitalTwinEntityService) ResourceManager.getInstance().getEntity("DigitalTwinEntityService");
        //先删除知识条目关系， todo
        removeEntityRelationFromGraph("Knowledge_relation","KnowledgeItem",entityCodes);
        entityService.deleteEntity(entityCodes);
        fireKnowledgeBaseEvent(entityCodes, Constant.KNOWLEDGEBASE_ITEM_DELETE_EVENT, null,false,0,0,null);
    }

    //10.更新知识/接收指定文档库、指定路径文件 //更新 知识全文条目、知识分段条目、知识分块条目
    @KLServiceDefinition(code = "updateKnowledge", name = "更新知识", description = "更新知识/接收指定文档库、指定路径文件", category = CategoryType.KNOWLEDGEBASE)
    @KLServiceResult(code = "result", name = "更新知识", description = "更新知识", dataType = "NOTHING")
    public void updateKnowledge(
            @KLServiceParameter(code = "entityCodes", name = "entityCodes", description = "entityCodes", dataType = "STRING") String entityCodes,
            @KLServiceParameter(code = "filePath", name = "文件路径", description = "文件路径", dataType = "STRING") String filePath
    ) throws Exception {
        //先调用删除知识条目
        deleteKnowledgeItem(entityCodes);
        //然后调用知识入库全流程
        gainKnowledge(filePath);
        //发送知识更新事件。
        fireKnowledgeBaseEvent(entityCodes, Constant.KNOWLEDGEBASE_ITEM_UPDATE_EVENT, null,false,0,0,null);
    }

    ///////////////
    //下面的服务直接从文档库copy
    //获取文档列表//含可选参数【是否递归】，//获取文档库中文档列表 、、直接从文档库本体copy整个listObjectNames服务
    @KLServiceDefinition(code = "listObjectNames", name = "文件列表", description = "文件列表")
    @KLServiceResult(code = "result", name = "执行结果", description = "列表", dataType = "Json_Array")
    public List<String> listObjectNames(
            @KLServiceParameter(code = "directory", name = "目录", description = "上传文件所放置的目录", dataType = "STRING", extraInfos = {"isRequired:false"}) String directory,
            @KLServiceParameter(code = "recursive", name = "是否递归", description = "是否递归", dataType = "BOOLEAN", extraInfos = {"isRequired:false"}) Boolean recursive) {
        return minioComponent.listObjectNames(FILE_REPOSITORY_BUCKET_NAME, getFile(directory) + "/", recursive);
    }
    @KLServiceDefinition(code = "upload", name = "上传文档到文档库", description = "上传文档到文档库", category = CategoryType.KNOWLEDGEBASE)
    @KLServiceResult(code = "result", name = "上传文档到文档库", description = "上传文档到文档库", dataType = "NOTHING")
    public void upload(
            @KLServiceParameter(code = "file", name = "", description = "是否递归", dataType = "FILE") byte[] file
    ) throws Exception {
        //TODO  z直接从文档库本体copy整个上传文档库服务

    }
    @KLServiceDefinition(code = "getPutDirectory", name = "获取新增目录", description = "获取新增目录。")
    @KLServiceResult(code = "result", name = "执行结果", description = "新增目录", dataType = "JSON")
    public com.alibaba.fastjson.JSONObject getPutDirectory(
            @KLServiceParameter(code = "directory", name = "目录", description = "上传文件所放置的目录", dataType = "STRING", extraInfos = {"isRequired:false"}) String directory) {
        com.alibaba.fastjson.JSONObject result = new com.alibaba.fastjson.JSONObject();
        result.put("bucket", FILE_REPOSITORY_BUCKET_NAME);
        result.put("directory", getFile(directory));
        result.put("secret", MD5.create().digestHex16(result.getString("bucket") + result.getString("directory")).substring(0, 6));
        return result;
    }

    @KLServiceDefinition(code = "removeObject", name = "删除文件", description = "删除文件。")
    @KLServiceResult(code = "result", name = "执行结果", description = "执行结果", dataType = "NOTHING")
    public void removeObject(
            @KLServiceParameter(code = "filename", name = "文件名", description = "文件名；格式：[dir/]test.doc; 如：aaa/test.doc; ", dataType = "STRING", extraInfos = {"isRequired:true"}) String filename) {
        minioComponent.removeObject(FILE_REPOSITORY_BUCKET_NAME, getFile(filename));
    }

    private String getFile(String file) {
        String entityCode = ThreadLocalUtil.getEntityCode();
        String twinCode = ThreadLocalUtil.getTwinCode();
        return StrUtil.isNotEmpty(file) ? twinCode + "/" + entityCode + "/" + file : twinCode + "/" + entityCode;
    }

    /**
     * 知识库配置
     */
    @Setter
    @Getter
    static class Config {
        private ProcessRule processRule;
        private PreProcessingRules preProcessingRules;
        private IndexRule indexRule;
        private RetrievalModel RetrievalModel;

        /**
         * 知识库配置-分段设置
         */
        @Setter
        @Getter
        static class ProcessRule {
            private String mode;
            private Integer segmentationMaxTokens;
            private String segmentationSeparator;
            private Integer segmentationChunkOverlap;
            private String parentMode;
            private String subchunkSegmentationSeparator;
            private Integer subchunkSegmentationMaxTokens;
        }

        /**
         * 知识库配置-文本预处理规则
         */
        @Setter
        @Getter
        static class PreProcessingRules {
            private Boolean removeExtraSpaces;
            private Boolean removeUrlsEmails;
        }

        /**
         * 知识库配置-索引方式
         */
        @Setter
        @Getter
        static class IndexRule {
            private String indexingTechnique;
            private String embeddingModel;
        }

        /**
         * 知识库配置-检索设置
         */
        @Setter
        @Getter
        static class RetrievalModel {
            private String searchMethod;
            private String reankingEnable;
            private Integer topK;
            private Boolean scoreThresholdEnabled;
            private Float scoreThreshold;
            private Float vectorWeight;
            private Float keywordWeight;
            private String rerankingModel;
        }
    }

}

