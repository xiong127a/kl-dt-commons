package com.zb.kl.kldtskeleton.skeleton;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.MD5;
import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntity;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntityConfig;
import com.zb.kl.kldtmetadata.metadata.annotations.*;
import com.zb.kl.kldtmetadata.types.*;
import com.zb.kl.kldtmetadata.types.basictypes.BasicBoolean;
import com.zb.kl.kldtmetadata.types.basictypes.BasicJSON;
import com.zb.kl.kldtmetadata.types.basictypes.BasicString;
import com.zb.kl.kldtmetadata.types.basictypes.BasicTimestamp;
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
import org.springframework.web.util.HtmlUtils;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Slf4j
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
//内置配置项
@KLConfigurationTables(definitions = {
        @KLConfigurationTable(code = KnowledgeBase.Config._PROCESS_RULE, name = "分段设置", description = "分段设置", multiRow = false, order = 1000, items = {
                @KLFieldDefinition(code = KnowledgeBase.Config.ProcessRule._MODE, name = "分段方式", dataType = "STRING", description = "分段方式 (custom:通用; hierarchical:父子分段;)", ordinal = 1, extraInfos = {"isRequired:true", "defaultValue:custom"}),
                @KLFieldDefinition(code = KnowledgeBase.Config.ProcessRule._SEGMENTATION_MAX_TOKENS, name = "分段最大长度", dataType = "INT", description = "分段最大长度", ordinal = 2, extraInfos = {"isRequired:true", "defaultValue:500"}),
                @KLFieldDefinition(code = KnowledgeBase.Config.ProcessRule._SEGMENTATION_SEPARATOR, name = "分段标识符", dataType = "STRING", description = "分段标识符", ordinal = 3, extraInfos = {"isRequired:true", "defaultValue:\\n\\n"}),
                @KLFieldDefinition(code = KnowledgeBase.Config.ProcessRule._SEGMENTATION_CHUNK_OVERLAP, name = "分段重叠大小", dataType = "INT", description = "分段重叠大小", ordinal = 4, extraInfos = {"isRequired:true", "defaultValue:50"}),
                @KLFieldDefinition(code = KnowledgeBase.Config.ProcessRule._PARENT_MODE, name = "父块模式", dataType = "STRING", description = "父块作用上下文 (paragraph:段落; full-doc:全文;)", ordinal = 5, extraInfos = {"isRequired:true", "defaultValue:paragraph"}),
                @KLFieldDefinition(code = KnowledgeBase.Config.ProcessRule._SUBCHUNK_SEGMENTATION_SEPARATOR, name = "子块分段标识符", dataType = "STRING", description = "子块分段标识符", ordinal = 10, extraInfos = {"isRequired:true", "defaultValue:\\n"}),
                @KLFieldDefinition(code = KnowledgeBase.Config.ProcessRule._SUBCHUNK_SEGMENTATION_MAX_TOKENS, name = "子块分段最大长度", dataType = "INT", description = "子块分段最大长度", ordinal = 7, extraInfos = {"isRequired:true", "defaultValue:200"})
        }),
        @KLConfigurationTable(code = KnowledgeBase.Config._PRE_PROCESSING_RULES, name = "文本预处理规则", description = "文本预处理规则", hidden = false, multiRow = false, order = 1001, items = {
                @KLFieldDefinition(code = KnowledgeBase.Config.PreProcessingRules._REMOVE_EXTRA_SPACES, name = "替换掉连续的空格、换行符和制表符", dataType = "BOOLEAN", description = "替换掉连续的空格、换行符和制表符", ordinal = 1, extraInfos = {"isRequired:true", "defaultValue:true"}),
                @KLFieldDefinition(code = KnowledgeBase.Config.PreProcessingRules._REMOVE_URLS_EMAILS, name = "删除所有URL和电子邮件地址", dataType = "BOOLEAN", description = "删除所有URL和电子邮件地址", ordinal = 2, extraInfos = {"isRequired:true", "defaultValue:false"})
        }),
        @KLConfigurationTable(code = KnowledgeBase.Config._INDEX_RULE, name = "索引方式", description = "索引方式", hidden = false, multiRow = false, order = 1002, items = {
                @KLFieldDefinition(code = KnowledgeBase.Config.IndexRule._INDEXING_TECHNIQUE, name = "索引方式", dataType = "STRING", description = "索引方式 (high_quality:高质量<向量>; economy:经济<关键字>); 索引方式为\"经济\"时检索方式是\"倒排索引\", 实际用的也是\"全文检索\";", ordinal = 1, extraInfos = {"isRequired:true", "defaultValue:high_quality"}),
                @KLFieldDefinition(code = KnowledgeBase.Config.IndexRule._EMBEDDING_MODEL, name = "高质量Embedding模型", dataType = "STRING", description = "高质量Embedding模型", ordinal = 2, extraInfos = {"isRequired:true", "defaultValue:bce-embedding-base_v1"})
        }),
        @KLConfigurationTable(code = KnowledgeBase.Config._RETRIEVAL_MODEL, name = "检索设置", description = "检索设置", hidden = false, multiRow = false, order = 1003, items = {
                @KLFieldDefinition(code = KnowledgeBase.Config.RetrievalModel._SEARCH_METHOD, name = "检索方式", dataType = "STRING", description = "检索方式 (semantic_search:向量; full_text_search:全文; hybrid_search:混合;)", ordinal = 1, extraInfos = {"isRequired:true", "defalutValue:semantic_search"}),
                @KLFieldDefinition(code = KnowledgeBase.Config.RetrievalModel._RERANKING_ENABLE, name = "Rerank模型开关", dataType = "BOOLEAN", description = "重排序模型开关; 当检索方式(searchMethod)为\"混合\"且此属性值为false时代表当前是\"权重设置\"; 重排序模型将根据候选文档列表与用户问题语义匹配度进行重新排序，从而改进语义排序的结果", ordinal = 2, extraInfos = {"isRequired:true", "defaultValue:true"}),
                @KLFieldDefinition(code = KnowledgeBase.Config.RetrievalModel._TOP_K, name = "topK", dataType = "INT", description = "top K; 范围:[1, 10]", ordinal = 3, extraInfos = {"isRequired:true", "defaultValue:3"}),
                @KLFieldDefinition(code = KnowledgeBase.Config.RetrievalModel._SCORE_THRESHOLD_ENABLED, name = "Score阈值开关", dataType = "BOOLEAN", description = "Score 阈值开关", ordinal = 4, extraInfos = {"isRequired:true", "defaultValue:false"}),
                @KLFieldDefinition(code = KnowledgeBase.Config.RetrievalModel._SCORE_THRESHOLD, name = "Score阈值", dataType = "FLOAT", description = "Score 阈值; 取值范围[0, 1]", ordinal = 5, extraInfos = {"isRequired:true", "defaultValue:0.5"}),
                @KLFieldDefinition(code = KnowledgeBase.Config.RetrievalModel._VECTOR_WEIGHT, name = "语义", dataType = "FLOAT", description = "权重设置-语义; 取值范围[0, 1]; 仅混合检索模式有效，且与reRank模型互斥", ordinal = 6, extraInfos = {"isRequired:true", "defaultValue:0.7"}),
                @KLFieldDefinition(code = KnowledgeBase.Config.RetrievalModel._KEYWORD_WEIGHT, name = "关键词", dataType = "FLOAT", description = "权重设置-关键词; 取值范围[0, 1]; 仅混合检索模式有效，且与reRank模型互斥", ordinal = 7, extraInfos = {"isRequired:true", "defaultValue:0.3"}),
                @KLFieldDefinition(code = KnowledgeBase.Config.RetrievalModel._RERANKING_MODEL, name = "Rerank模型", dataType = "STRING", description = "Rerank模型名称; 当前检索是Rerank模型时生效;", ordinal = 8, extraInfos = {"isRequired:true", "defaultValue:bge-reranker-base"})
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
        @KLRelationDefinition(id = "Knowledge_relation", code = "Knowledge_relation", name = "包含", description = "知识库包含知识条目", linkType = LinkType.O2M,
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
    private static final String VECTOR_TABLE_NAME_PREFIX = "knowledge_base_chunk_vector_";

    private final static ExecutorService executor = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors() / 2);
    private static final  TextChuncks textChuncks;

    private static DigitalTwinEntityService entityService ;

    static {

        textChuncks = new TextChuncks();
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        entityMapper = SpringContextUtil.getBean(DigitalTwinEntityMapper.class);

    }

    @Override
    public void initializeEntity() throws Exception {
        super.initializeEntity();

        entityService = (DigitalTwinEntityService) ResourceManager.getInstance().getEntity("DigitalTwinEntityService");

        embeddingSearchService = SpringContextUtil.getBean(EmbeddingSearchService.class);

    }

    @Override
    public void afterCreateEntity(DigitalTwinEntity entity) {
        super.afterCreateEntity(entity);
        List<ColumnDefinition> columns = new ArrayList<>();
        String tableName = VECTOR_TABLE_NAME_PREFIX + entity.getEntityCode().toLowerCase();
        columns.add(creatColumn(tableName,"code","String",false));
        columns.add(creatColumn(tableName, "chunk_text", "text", false));
        columns.add(creatColumn(tableName, "vector", "float_vector", true));
        columns.add(creatColumn(tableName, "start_offset", "INT", false));
        columns.add(creatColumn(tableName, "end_offset", "INT", false));
        columns.add(creatColumn(tableName, "full_text_entity_code", "STRING", false));
        columns.add(creatColumn(tableName, "section_entity_code", "STRING", false));
        columns.add(creatColumn(tableName, "filepath", "STRING", false));
        columns.add(creatColumn(tableName, "file_code", "STRING", false));
        embeddingSearchService.create(columns);
        log.info("[Manticore] 创建表（{}）成功！", tableName);
    }

    //=========================内置服务===========================

//    @KLServiceDefinition(code = "getObject", name = "文件字节数组", description = "获取文件字节数组。")
//    @KLServiceResult(code = "result", name = "执行结果", description = "文件字节数组", dataType = "BYTE_ARRAY")
    private byte[] getObject(
//            @KLServiceParameter(code = "filename", name = "文件名", description = "文件名；格式：[dir/]test.doc; 如：aaa/test.doc; ", dataType = "STRING", extraInfos = {"isRequired:true"})
            String filename) {

        try (InputStream inputStream = minioComponent.getObject(FILE_REPOSITORY_BUCKET_NAME, getFile(filename))){

            return inputStream.readAllBytes();
        } catch (Exception e) {
            log.error("获取文件异常！{}", e.getMessage());
            throw StatusCodeException.error(StatusCode.E_INVALID_PARAM, "当前知识库不存在该文档.");
        }
    }

    //1.新增知识//知识内容入库处理全流程，入参为
    @KLServiceDefinition(code = "gainKnowledgeFromDoc", name = "新增知识", description = "将指定文档加入知识库", category = CategoryType.KNOWLEDGEBASE)
    @KLServiceResult(code = "result", name = "新增结果", description = "知识入库全的结果", dataType = "NOTHING")
    public void gainKnowledgeFromDoc(
            @KLServiceParameter(code = "path", name = "文件路径", description = "待新增入库的文件路径", dataType = "STRING", extraInfos = {"isRequired:true"}) String filePath
    ) throws Exception {

        if (StringUtils.isBlank(filePath)) {

            throw StatusCodeException.error(StatusCode.E_INVALID_PARAM, "待入库的文档路径不能为空.");
        }


        //知识入库开始时间
        long startTime = System.currentTimeMillis();

        byte[] rawData = getObject(filePath);
        if (null == rawData || rawData.length <= 0) {

            throw StatusCodeException.error(StatusCode.E_INVALID_PARAM, String.format("未能正确获取从文档【%s】中获取内容，或文档内容为空.", filePath));
        }

        String docRecordID = addDocProcessRecord(filePath, rawData.length, startTime);
        if (log.isDebugEnabled()) {

            log.debug("知识库[{}]开始处理文档[{}]-[{}]....", ThreadLocalUtil.getEntityCode(), docRecordID, filePath);
        }

        //4.通过tika 提取数据，
        String text = extractContentFromRawData(rawData);

        final LocalStoreInfo contextInfo = ThreadLocalUtil.getLocalStoreInfo().clone();
        final String currentEntity = contextInfo.getEntityCode();
        executor.submit(()-> {

            try (DigitalEntityReserver ignored = new DigitalEntityReserver(contextInfo.clone())) {
                extractKnowledge(text, startTime, filePath, docRecordID);
            } catch (Exception e) {

                log.error(String.format("知识库[%s]开始处理文档[%s]-[%s]出现异常.", currentEntity, docRecordID, filePath), e);
//                throw new RuntimeException(e);
            }
        });

        if (log.isDebugEnabled()) {

            log.debug("知识库[{}]开始处理文档[{}]-[{}]结束", ThreadLocalUtil.getEntityCode(), docRecordID, filePath);
        }
    }


    private void extractKnowledge( String content, long startTime, String filePath, String docRecordID) throws Exception {

        if (StringUtils.isBlank(content)) {

            return;
        }

        if (startTime <= 0) {
            startTime = System.currentTimeMillis();
        }

        if (StringUtils.isBlank(filePath)) {
            filePath = "用户自定义文本";
        }

        // 1、先获取配置信息
//        JSONObject settingInfo = getConfiguration();
        Config knowledgeBaseConfig = getKnowledgeBaseConfig();

        //2.获取文本预分段配置信息
        Config.ProcessRule chunkConf = knowledgeBaseConfig.getProcessRule();
        String chunkType = chunkConf.getMode();
        int segmentationMaxTokens = chunkConf.getSegmentationMaxTokens();
        String segmentationSeparator = chunkConf.getSegmentationSeparator();
        int segmentationChunkOverlap = chunkConf.getSegmentationChunkOverlap();
        String parentMode = chunkConf.getParentMode();
        int subchunkSegmentationMaxTokens = chunkConf.getSubchunkSegmentationMaxTokens();
        String subchunkSegmentationSeparator = chunkConf.getSubchunkSegmentationSeparator();

        //3.获取文本预处理配置信息
        Config.PreProcessingRules textPreprocessSet = knowledgeBaseConfig.getPreProcessingRules();
        boolean replaceString = textPreprocessSet.getRemoveExtraSpaces();
        boolean deleteString = textPreprocessSet.getRemoveUrlsEmails();

        //4.获取知识库索引配置信息
        Config.IndexRule indexSet = knowledgeBaseConfig.getIndexRule();
        //String HighQualityEmbedding = indexSet.getString("embeddingModel");
        String indexingTechnique = indexSet.getIndexingTechnique();
        /*if (!settingInfo.has("retrievalModel") || settingInfo.getJSONObject("retrievalModel").isEmpty()) {
            throw StatusCodeException.error(StatusCode.E_NOT_FOUND, String.format("请先配置检索设置参数", ThreadLocalUtil.getEntityCode()));
        }
        JSONObject retrievalSet = settingInfo.getJSONObject("retrievalModel");//.getJSONObject(0);
        String reRankModel = retrievalSet.getString("rerankingEnable");*/

        try {
            //5.文本预处理
//            content = TextPreprocessSet(content, replaceString, deleteString);

            //6.把数据赋值到知识全文条目，并发送此事件
            String fullTextEntityCode = createFullTextItem(content, filePath, chunkType, segmentationMaxTokens, segmentationSeparator, segmentationChunkOverlap, parentMode, subchunkSegmentationSeparator, subchunkSegmentationMaxTokens);
            if (StringUtils.isNoneBlank(docRecordID)) {
                updateDocProcessRecord(docRecordID, chunkType, chunkConf, fullTextEntityCode, System.currentTimeMillis(), indexingTechnique);
            }
            //7.对抽取后的文本分块
            DataSet dataSet = segmentationText(content, chunkType, segmentationMaxTokens, segmentationSeparator, segmentationChunkOverlap, parentMode, subchunkSegmentationSeparator, subchunkSegmentationMaxTokens);

            if (log.isDebugEnabled()) {

                log.debug("知识库[{}]按配置处理文档[{}]，解析后共产生[{}]个分块......", ThreadLocalUtil.getEntityCode(), filePath, dataSet.getLength());
            }

            if (dataSet.isEmpty()) {
                if (StringUtils.isNoneBlank(docRecordID)) {
                    updateDocProcessStatus(docRecordID, "分段失败", false);
                }

                return;
            }

            // 分完块之后，对每个块的文本内容进行处理 todo
            //preprocessChunk(dataSet, replaceString, deleteString);

            //8.并将分块信息赋值到 知识分块条目属性和知识分段条目属性
            saveChunk(dataSet, fullTextEntityCode, filePath, docRecordID);

            //9.知识库保存完成 发送事件
            long endTime = System.currentTimeMillis();
            if (StringUtils.isNoneBlank(docRecordID)) {
                updateDocProcessStatus(docRecordID, "可用", true);
            }
            fireKnowledgeBaseEvent(null, Constant.KNOWLEDGEBASE_GAIN_COMPLETED_EVENT, fullTextEntityCode, true, startTime, endTime, "分块结果保存到了知识条目和向量数据库中了");
        } catch (Exception e) {
            log.error("知识入库过程中出现错误   ,", e);
            if (StringUtils.isNoneBlank(docRecordID)) {
                updateDocProcessStatus(docRecordID, "错误", false);
            }
            throw new RuntimeException(e);
        }
    }

    private DataSet preprocessChunk(DataSet dataSet, boolean replaceString, boolean deleteString){
        for (KVCollection ochunk : dataSet.getData()) {
            JSONObject segmentObj = (JSONObject) ochunk.getValue("json");
            if (segmentObj.has("childChunks")) {
                JSONArray childItemObjArry = segmentObj.getJSONArray("childChunks");
                for (int i = 0; i <= childItemObjArry.length() - 1; i++) {
                    JSONObject chunk = childItemObjArry.getJSONObject(i);
                    String chunk_text = TextPreprocessSet(chunk.getString("text"), replaceString, deleteString);
                    chunk.put("text", chunk_text);
                }
            }
        }
        return dataSet;
    }
    //文本预处理
    // 1.替换掉连续的空格、换行符和制表符
    // 2.删除所有URL和电子邮件地址
    private String TextPreprocessSet(String tikaString, boolean replaceString, boolean deleteString){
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

        if (StringUtils.isBlank(text)) {

            throw StatusCodeException.error(StatusCode.E_INVALID_PARAM, "不能将空文本加入知识库.");
        }

        int tLen = text.length();
        String prefix = null;
        String postfix = null;
        if (log.isDebugEnabled()) {

            if (tLen > 50) {
                prefix = StringUtils.substring(text,0, 10);
                postfix = StringUtils.substring(text, tLen - 11, tLen - 1);
                log.debug("知识库[{}]开始处理用户自定义文本[{}]....[{}]", ThreadLocalUtil.getEntityCode(), prefix, postfix);
            } else {
                log.debug("知识库[{}]开始处理用户自定义文本[{}]....", ThreadLocalUtil.getEntityCode(), text);
            }
        }

        extractKnowledge(text, 0, null, null);

        if (log.isDebugEnabled()) {

            if (null != prefix) {

                log.debug("知识库[{}]处理用户自定义文本[{}]....[{}]结束", ThreadLocalUtil.getEntityCode(), prefix, postfix);
            } else {

                log.debug("知识库[{}]处理用户自定义文本[{}]结束", ThreadLocalUtil.getEntityCode(), text);
            }
        }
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

    public Config getKnowledgeBaseConfig() {
        JSONObject configObj = getConfiguration();
        log.info("当前知识库实体配置（转换前、org.json）：" + configObj.toString());
        Config config = new Config();
        String processRuleStr = configObj.getJSONArray(Config._PROCESS_RULE).getJSONObject(0).toString();
        Config.ProcessRule processRule = JSON.parseObject(processRuleStr, Config.ProcessRule.class);
        config.setProcessRule(processRule);
        String preProcessingRulesStr = configObj.getJSONArray(Config._PRE_PROCESSING_RULES).getJSONObject(0).toString();
        Config.PreProcessingRules preProcessingRules = JSON.parseObject(preProcessingRulesStr, Config.PreProcessingRules.class);
        config.setPreProcessingRules(preProcessingRules);
        String indexRuleStr = configObj.getJSONArray(Config._INDEX_RULE).getJSONObject(0).toString();
        Config.IndexRule indexRule = JSON.parseObject(indexRuleStr, Config.IndexRule.class);
        config.setIndexRule(indexRule);
        String retrievalModelStr = configObj.getJSONArray(Config._RETRIEVAL_MODEL).getJSONObject(0).toString();
        Config.RetrievalModel retrievalModel = JSON.parseObject(retrievalModelStr, Config.RetrievalModel.class);
        config.setRetrievalModel(retrievalModel);
        log.info("当前知识库实体配置（转换后、对象）：" + JSON.toJSONString(config));
        return config;
    }

    public JSONObject getConfiguration() {

        LocalStoreInfo storeInfo = ThreadLocalUtil.getLocalStoreInfo();
        assert null != storeInfo : "知识库实体执行上下问为空。";

        DigitalTwinEntityConfig configuration = entityConfigMapper.getByEntityCode(storeInfo.getEntityCode());
        if (configuration == null) {

            throw new StatusCodeException(StatusCode.E_SERVICE_UNAVAILABLE, String.format("知识库实体【%s】未正常初始化.", storeInfo.getEntityCode()));
        }

        JSONObject settingInfo = new JSONObject(configuration.getConfigInfo());
        if (settingInfo.isEmpty()) {

            throw new StatusCodeException(StatusCode.E_SERVICE_UNAVAILABLE, String.format("知识库实体【%s】初始化配置为空.", storeInfo.getEntityCode()));
        }

        if (!settingInfo.has(Config._PROCESS_RULE) || settingInfo.getJSONArray(Config._PROCESS_RULE).isEmpty()) {

            throw StatusCodeException.error(StatusCode.E_SERVICE_UNAVAILABLE, "请先配置分块所需参数.");
        }

        if (!settingInfo.has(Config._PRE_PROCESSING_RULES) || settingInfo.getJSONArray(Config._PRE_PROCESSING_RULES).isEmpty()) {
            throw StatusCodeException.error(StatusCode.E_NOT_FOUND, "请先配置文本预处理设置参数");
        }

        if (!settingInfo.has(Config._INDEX_RULE) || settingInfo.getJSONArray(Config._INDEX_RULE).isEmpty()) {
            throw StatusCodeException.error(StatusCode.E_NOT_FOUND, "请先配置索引设置参数");
        }

        if (!settingInfo.has(Config._RETRIEVAL_MODEL) || settingInfo.getJSONArray(Config._RETRIEVAL_MODEL).isEmpty()) {
            throw StatusCodeException.error(StatusCode.E_NOT_FOUND, "请先配置检索设置参数");
        }

        if (log.isDebugEnabled()) {

            log.debug("知识库[{}]按配置处理文档当前配置信息：[{}]", ThreadLocalUtil.getEntityCode(), configuration.getConfigInfo());
        }

        return settingInfo;
    }

    //创建实体
    private DigitalTwin creatEntity(String entityName, String entityCode, String twinCode, String organizationId, String abilityCode) throws Exception {

        DigitalTwin twin = DigitalTwinManager.getInstance().getEntity(twinCode);
        if (null == twin) {
            log.error("指定的本体【{}】不存在！", twinCode);
            return null;
        }

        entityService.addOrganizationEntity(entityName, entityCode, twinCode , twin.getName(), organizationId, null, abilityCode, 2, null, null,  null, null);

        return twin;
    }

    //创建一个知识全文条目实体，并给属性赋值，然后发送事件
    private String createFullTextItem(String text, String sourcePath, String chunkType, int segmentationMaxTokens, String segmentationSeparator, int segmentationChunkOverlap, String parentMode, String subchunkSegmentationSeparator, int subchunkSegmentationMaxTokens) throws Exception {

       String fileName = new File(sourcePath).getName();

        LocalStoreInfo localStoreInfo = ThreadLocalUtil.getLocalStoreInfo().clone();
        String abilityCode = localStoreInfo.getAbilityCode();
        DigitalTwinEntity knowledgeBase = entityMapper.queryEntityByCode(localStoreInfo.getEntityCode());
        String knowledgeBaseId =knowledgeBase.getId();
        String entityCode = String.format("full_item_%s", StrUtil.uuid().replaceAll("-", ""));
        String entityName = String.format("全文条目_%s", fileName);

        DigitalTwin fullTextItem = creatEntity(entityName, entityCode, "KnowledgeFullTextItem", knowledgeBaseId, abilityCode);
        if (null == fullTextItem) {
            log.error("无法获取高质量嵌入模型的数字孪生实体。模型编码: KnowledgeFullTextItem");
            throw new Exception("模型服务未正确配置或未启动");
        }

        localStoreInfo.setTwinCode("KnowledgeFullTextItem").setEntityCode(entityCode).setEntityDataId(entityCode);
        try (DigitalEntityReserver ignored = new DigitalEntityReserver(localStoreInfo)) {

            KVCollection serviceArgs = new KVCollection();
            serviceArgs.put("propertyName", new BasicString("PROP_KnowledgeItem"));
            JSONObject baseItemValues= new JSONObject();
            baseItemValues.put("content", HtmlUtils.htmlEscape(text));
            baseItemValues.put("startOffset",0);
            baseItemValues.put("endOffset",text.length()-1);
            serviceArgs.put("aspectPropValues", new BasicJSON(baseItemValues));
            serviceArgs.put("entityCode", new BasicString(entityCode));
            fullTextItem.executeService("setPropertyValues", serviceArgs);

            serviceArgs.clear();
            serviceArgs.put("propertyName", new BasicString("PROP_KnowledgeFullTextItem"));
            JSONObject values= new JSONObject();
            values.put("sourcePath",sourcePath);
            values.put("mode",chunkType);
            values.put("segmentationMaxTokens",segmentationMaxTokens);
            values.put("segmentationSeparator",segmentationSeparator);
            values.put("segmentationChunkOverlap",segmentationChunkOverlap);
            values.put("parentMode",parentMode);
            values.put("subchunkSegmentationMaxTokens", subchunkSegmentationMaxTokens);
            values.put("subchunkSegmentationSeparator",subchunkSegmentationSeparator);
            serviceArgs.put("aspectPropValues", new BasicJSON(values));
            serviceArgs.put("entityCode", new BasicString(entityCode));
            fullTextItem.executeService("setPropertyValues", serviceArgs);
        }

        setRelationEntityCode("Knowledge_relation", "KnowledgeFullTextItem", entityCode);
        fireKnowledgeBaseEvent(entityCode, Constant.KNOWLEDGEBASE_ITEM_CREATE_EVENT, null,false,0,0,null);

        return entityCode;
    }

    //创建一个知识分段条目实体，并给属性赋值，然后发送事件
    private void addNewSectionItem(JSONObject sectionItemObj, String sectionItemCode, String sectionItemName, String fullTextItemCode) throws Exception {

        LocalStoreInfo localStoreInfo = ThreadLocalUtil.getLocalStoreInfo();
        String abilityCode = localStoreInfo.getAbilityCode();
        DigitalTwinEntity entity = entityMapper.queryEntityByCode(localStoreInfo.getEntityCode());
        String knowledgeBaseId =entity.getId();

        DigitalTwin sectionItem = creatEntity(sectionItemName, sectionItemCode, "KnowledgeSectionItem", knowledgeBaseId, abilityCode);
        if (null == sectionItem) {
            log.error("无法获取高质量嵌入模型的数字孪生实体。模型编码: KnowledgeSectionItem");
            throw new Exception("模型服务未正确配置或未启动");
        }

        //KnowledgeSectionItem knowledgeSectionItem = (KnowledgeSectionItem) KnowledgeSectionItemTwin;
        localStoreInfo.setTwinCode("KnowledgeSectionItem").setEntityCode(sectionItemCode).setEntityDataId(sectionItemCode);
        try (DigitalEntityReserver ignored = new DigitalEntityReserver(localStoreInfo)) {

            KVCollection serviceArgs = new KVCollection();
            serviceArgs.put("propertyName", new BasicString("PROP_KnowledgeItem"));
            JSONObject baseItemValues= new JSONObject();
            baseItemValues.put("content", HtmlUtils.htmlEscape(sectionItemObj.getString("text")));
            baseItemValues.put("startOffset", sectionItemObj.getInt("start"));
            baseItemValues.put("endOffset", sectionItemObj.getInt("end"));
            serviceArgs.put("aspectPropValues", new BasicJSON(baseItemValues));
            serviceArgs.put("entityCode", new BasicString(sectionItemCode));
            sectionItem.executeService("setPropertyValues", serviceArgs);

            serviceArgs.clear();
            serviceArgs.put("propertyName", new BasicString("PROP_KnowledgeSectionItem"));
            JSONObject values = new JSONObject();
            values.put("fullTextCode", fullTextItemCode);
            serviceArgs.put("aspectPropValues", new BasicJSON(values));
            serviceArgs.put("entityCode", new BasicString(sectionItemCode));
            sectionItem.executeService("setPropertyValues", serviceArgs);

            sectionItem.setRelationEntityCode("REF_Section_Belong_FullText","KnowledgeFullTextItem", fullTextItemCode);
        }

        setRelationEntityCode("Knowledge_relation", "KnowledgeSectionItem", sectionItemCode);
        fireKnowledgeBaseEvent(sectionItemCode, Constant.KNOWLEDGEBASE_ITEM_CREATE_EVENT,null,false,0,0,null);
    }


    private String addDocProcessRecord(String filePath, int length, long startTime) throws Exception {

        JSONObject values = new JSONObject();

        String uniqueId = StrUtil.uuid().replaceAll("-", "");
        values.put("docName", new File(filePath).getName());
        values.put("size", length);
        values.put("path", filePath);
        values.put("createTime", new DateTime(startTime));
        values.put("uniqueId", uniqueId);
        values.put("status", "处理中");
        values.put("enableStatus", false);
        List<JSONObject> dataJson = new ArrayList<>();
        dataJson.add(values);

        addDataTable("PROP_KnowledgeBaseDocList", dataJson);

        return uniqueId;
    }

    public void updateDocProcessRecord(String docRecordID, String mode, Config.ProcessRule config, String knowledgeItemEntityCode, long updateTime, String indexingTechnique) throws Exception {

        JSONObject values = new JSONObject();
        values.put("idKey", "uniqueId");
        values.put("idValue", docRecordID);
        values.put("mode",mode);
        values.put("config", JSON.toJSONString(config));
        values.put("fullItemCode", knowledgeItemEntityCode);
        values.put("updateTime", new DateTime(updateTime));
        values.put("indexingTechnique",indexingTechnique);
        List<JSONObject> dataJson = new ArrayList<>();
        dataJson.add(values);

        addDataTable("PROP_KnowledgeBaseDocList", dataJson);
    }

    private void updateDocProcessStatus(String docRecordID, String status, Boolean enableStatus) throws Exception {

        assert StringUtils.isNotBlank(docRecordID) : "更新文档处理状态参数, 文档处理记录ID【docRecordID】不能为空";

        if (StringUtils.isBlank(status) && null == enableStatus) {
            return;
        }

        JSONObject values = new JSONObject();
        values.put("idKey", "uniqueId");
        values.put("idValue", docRecordID);
        if (StringUtils.isNotBlank(status)) {
            values.put("status", status);
        }
        if (null != enableStatus) {
            values.put("enableStatus", enableStatus);
        }
        values.put("updateTime",new DateTime(System.currentTimeMillis()));
        List<JSONObject> dataJson = new ArrayList<>();
        dataJson.add(values);

        addDataTable("PROP_KnowledgeBaseDocList", dataJson);
    }

    private JSONArray getDocList() throws Exception {
        JSONArray docList = dataQueryList(1, 10000, null, "PROP_KnowledgeBaseDocList");
        return docList;
    }
    //创建一个知识分块条目实体，并给属性赋值，然后发送事件
    public void saveChunkItemEntity(JSONObject chunkItemObj, String chunkItemName, String chunkItemCode, String sectionItemCode, String fullTextEntityCode, String knowledgeBaseID, String abilityCode) throws Exception {
        LocalStoreInfo newStoreInfo = ThreadLocalUtil.getLocalStoreInfo().clone();

        DigitalTwin chunkItem = creatEntity(chunkItemName, chunkItemCode, "KnowledgeChunkItem", knowledgeBaseID, abilityCode);
        if (null == chunkItem) {
            log.error("无法获取高质量嵌入模型的数字孪生实体。模型编码: KnowledgeChunkItem");
            throw new Exception("模型服务未正确配置或未启动");
        }

        //KnowledgeChunkItem knowledgeChunkItem = (KnowledgeChunkItem) KnowledgeChunkItemTwin;
        newStoreInfo.setTwinCode("KnowledgeChunkItem").setEntityCode(chunkItemCode).setEntityDataId(chunkItemCode);
        try (DigitalEntityReserver ignored = new DigitalEntityReserver(newStoreInfo)) {

            KVCollection serviceArgs = new KVCollection();
            serviceArgs.put("propertyName", new BasicString("PROP_KnowledgeItem"));
            JSONObject baseItemValues= new JSONObject();
            baseItemValues.put("content", HtmlUtils.htmlEscape(chunkItemObj.getString("text")));
            baseItemValues.put("startOffset", chunkItemObj.getInt("start"));
            baseItemValues.put("endOffset", chunkItemObj.getInt("end"));
            serviceArgs.put("aspectPropValues", new BasicJSON(baseItemValues));
            serviceArgs.put("entityCode", new BasicString(chunkItemCode));
            chunkItem.executeService("setPropertyValues", serviceArgs);


            serviceArgs.clear();
            serviceArgs.put("propertyName", new BasicString("PROP_KnowledgeChunkItem"));
            JSONObject values = new JSONObject();
            values.put("fullTextCode", fullTextEntityCode);
            if (StringUtils.isNoneBlank(sectionItemCode)) {

                values.put("sectionCode", sectionItemCode);
            }
            serviceArgs.put("aspectPropValues", new BasicJSON(values));
            serviceArgs.put("entityCode", new BasicString(chunkItemCode));
            chunkItem.executeService("setPropertyValues", serviceArgs);

            if (StringUtils.isNoneBlank(sectionItemCode)) {
                chunkItem.setRelationEntityCode("REF_Chunk_Belong_Section", "KnowledgeSectionItem", sectionItemCode);
            } else {
                chunkItem.setRelationEntityCode("REF_Chunk_Belong_FullText","KnowledgeFullTextItem", fullTextEntityCode);
            }
        }

        setRelationEntityCode("Knowledge_relation", "KnowledgeChunkItem", chunkItemCode);
        fireKnowledgeBaseEvent(chunkItemCode, Constant.KNOWLEDGEBASE_ITEM_CREATE_EVENT, null,false,0,0,null);
    }

    /**
     * 3.文档内容分块//返回结构按分段配置结构定义，分段配置参数可选，也用于客户端预览【可重写】
     *
     * @return
     * @throws Exception
     */
    @KLServiceDefinition(code = "segmentationText", name = "文档内容分块", description = "返回结构按分段配置结构定义，分段配置参数可选，也用于客户端预览", category = CategoryType.KNOWLEDGEBASE)
    @KLServiceResult(code = "result", name = "文档内容分块", description = "文档内容分块", dataType = "DATASET")
    public DataSet segmentationText(
            @KLServiceParameter(code = "text", name = "待分块文档", description = "待分块文档", dataType = "STRING", extraInfos = {"isRequired:false"}) String text,
            @KLServiceParameter(code = "mode", name = "分段方式", dataType = "STRING", description = "分段方式 (custom:通用; hierarchical:父子分段;)", extraInfos = {"isRequired:true", "defaultValue:custom"})String chunkType,
            @KLServiceParameter(code = "segmentationMaxTokens", name = "分段最大长度", dataType = "INT", description = "分段最大长度", extraInfos = {"isRequired:true", "defaultValue:500"})Integer segmentationMaxTokens,
            @KLServiceParameter(code = "segmentationSeparator", name = "分段标识符", dataType = "STRING", description = "分段标识符", extraInfos = {"isRequired:true", "defaultValue:\\n\\n"})String segmentationSeparator,
            @KLServiceParameter(code = "segmentationChunkOverlap", name = "分段重叠大小", dataType = "INT", description = "分段重叠大小", extraInfos = {"isRequired:true", "defaultValue:50"})Integer segmentationChunkOverlap,
            @KLServiceParameter(code = "parentMode", name = "父块模式", dataType = "STRING", description = "父块作用上下文 (paragraph:段落; full-doc:全文;)",  extraInfos = {"isRequired:true", "defaultValue:paragraph"})String parentMode,
            @KLServiceParameter(code = "subchunkSegmentationSeparator", name = "子块分段标识符", dataType = "STRING", description = "子块分段标识符", extraInfos = {"isRequired:true", "defaultValue:\\n"})String subchunkSegmentationSeparator,
            @KLServiceParameter(code = "subchunkSegmentationMaxTokens", name = "子块分段最大长度", dataType = "INT", description = "子块分段最大长度", extraInfos = {"isRequired:true", "defaultValue:200"})Integer subchunkSegmentationMaxTokens
    ) throws Exception {

        DataSet dataSet = textChuncks.chooseMode(text, chunkType, segmentationMaxTokens, segmentationSeparator, segmentationChunkOverlap, parentMode, subchunkSegmentationSeparator, subchunkSegmentationMaxTokens);//generalChunk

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

    private ColumnDefinition creatColumn(String tableName, String columnName, String columnType, Boolean isVector) {
        ColumnDefinition cd = new ColumnDefinition();
        cd.setTableName(tableName);
        cd.setColumnName(columnName);
        cd.setColumnType(columnType);
        cd.setIsVector(isVector);
        return cd;
    }

    private ColumnValue setColumnValue(String columnName, Object columnValu, Boolean isVector) {
        ColumnValue columnValue = new ColumnValue();
        columnValue.setColumnName(columnName);
        columnValue.setColumnValue(columnValu);
        columnValue.setIsVector(isVector);
        return columnValue;
    }


    //5.索引存储//按照检索配置，将向量索引、全文检索保存至manticore search，并建立与条目关系
    //保存块信息到 manticore、知识分块条目属性、知识分段条目属性
//    @KLServiceDefinition(code = "saveChunk", name = "块存储", description = "存储向量化块", category = CategoryType.KNOWLEDGEBASE )
//    @KLServiceResult(code = "result", name = "向量化块", description = "向量化块", dataType = "NOTHING")
    public void saveChunk(
//            @KLServiceParameter(code = "chunksDataSet", name = "文本块集合", description = "分段后的文本块集合", dataType = "DATASET" )
            DataSet dataSet,
//            @KLServiceParameter(code = "fullTextEntityCode", name = "全文条目实体编码", description = "全文条目实体编码", dataType = "STRING")
            String fullTextEntityCode,
//            @KLServiceParameter(code = "filePath", name = "文档路径", description = "文档路径", dataType = "STRING")
            String filePath,
            String docRecordID
    ) throws Exception {

        LocalStoreInfo localStoreInfo = ThreadLocalUtil.getLocalStoreInfo().clone();
        String abilityCode = localStoreInfo.getAbilityCode();
        String entityCode = localStoreInfo.getEntityCode();
        DigitalTwinEntity entity = entityMapper.queryEntityByCode(entityCode);
        String knowledgeBaseID =entity.getId();
        String fileName = new File(filePath).getName();//List.of(fullTextEntityCode.split("_")).get(2);
        try (DigitalEntityReserver ignored = new DigitalEntityReserver(localStoreInfo)) {

            for (KVCollection ochunk : dataSet.getData()) {
                JSONObject segmentObj = (JSONObject) ochunk.getValue("json");
                if (segmentObj.has("childChunks")) {
                    JSONArray childItemObjArry = segmentObj.getJSONArray("childChunks");
                    if(null == childItemObjArry || childItemObjArry.isEmpty()) {
                        continue;
                    }
//                  //给知识分段条目属性赋值

                    String sectionItemCode = String.format("section_item_%s", IdUtil.fastSimpleUUID());
                    String sectionItemName = String.format("分段条目_%s", fileName);

                    //创建一个知识分段条目，并给属性赋值，然后发送事件
                    addNewSectionItem(segmentObj, sectionItemCode, sectionItemName, fullTextEntityCode);
                    for (int i = 0; i <= childItemObjArry.length() - 1; i++) {
                        addNewChunkItem(entityCode, fullTextEntityCode, childItemObjArry.getJSONObject(i), fileName, sectionItemCode, true, docRecordID, knowledgeBaseID, abilityCode);
                    }
                } else {  //通用分块

                    addNewChunkItem(entityCode, fullTextEntityCode, segmentObj,  fileName, null, false, docRecordID, knowledgeBaseID, abilityCode);
                }
            }

        } catch (JSONException e) {
            throw new RuntimeException(e);
        }

    }

    private void addNewChunkItem(String entityCode, String fullTextEntityCode, JSONObject chunkItemObj, String fileName, String sectionItemCode, boolean isHierarchicalMode, String docRecordID, String knowledgeBaseID, String abilityCode) throws Exception {

        /** 保存分块条目实体并发送事件 */
        List<ColumnValue> documentData = new ArrayList<>();
        String chunkItemCode = String.format("chunk_item_%s", StrUtil.uuid().replaceAll("-", ""));
        String chunkItemName = String.format("分块条目_%s", fileName);
        //把父子分块子块存到知识分块条目属性中
        saveChunkItemEntity(chunkItemObj, chunkItemName, chunkItemCode, sectionItemCode, fullTextEntityCode, knowledgeBaseID, abilityCode);

        /** 分块建立向量所用 */
        documentData.add(setColumnValue("code",chunkItemCode,false));
        if(chunkItemObj.has("text") && !chunkItemObj.getString("text").isEmpty()) {
            documentData.add(setColumnValue("chunk_text", chunkItemObj.getString("text"), false));
            documentData.add(setColumnValue("vector", chunkItemObj.getString("text"), true));
        }
        documentData.add(setColumnValue("start_offset", chunkItemObj.getInt("start"), false));
        documentData.add(setColumnValue("end_offset", chunkItemObj.getInt("end"), false));
        documentData.add(setColumnValue("full_text_entity_code", fullTextEntityCode, false));
        if(isHierarchicalMode) {
            documentData.add(setColumnValue("section_entity_code", sectionItemCode, false));
        }
        documentData.add(setColumnValue("filepath", fileName, false));
        if(StringUtils.isNoneBlank(docRecordID)) {
            documentData.add(setColumnValue("file_code", docRecordID, false));
        }

        TableData tableData = new TableData();
        tableData.setTableName(VECTOR_TABLE_NAME_PREFIX + entityCode.toLowerCase());
        tableData.setDocumentData(documentData);
        embeddingSearchService.insert(tableData);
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
        try {
            //TextReRank rerankModel = new TextReRank();
            TextReRank rerankModel = SpringContextUtil.getBean(TextReRank.class);
//            String modelPath = "D:/work/knowledge_base_system/rerank_models/"+reRankModel+"/onnx/model.onnx";
//            String tokenizerPath = "D:/work/knowledge_base_system/rerank_models/"+reRankModel+"/tokenizer.json";
//            rerankModel.initialize(modelPath,tokenizerPath,reRankModel);
            DataSet dataSet = rerankModel.rerank(query, topK, docs);
//            textReRank.initialize(modelPath,tokenizerPath,reRankModel);
//            DataSet dataSet = textReRank.rerank(query, topK, docs);
            return dataSet;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    //6.知识召回//含可选参数【是否递归】
    @KLServiceDefinition(code = "retrieve", name = "知识召回", description = "从知识库检索出相关文本块列表", category = CategoryType.KNOWLEDGEBASE)
    @KLServiceResult(code = "result", name = "文本块列表", description = "文本块列表", dataType = "STRING_ARRAY")
    public DataSet retrieve(
            @KLServiceParameter(code = "query", name = "查询文本", description = "查询文本", dataType = "STRING") String query,
            @KLServiceParameter(code = "isRecursive", name = "是否递归", description = "是否递归", dataType = "BOOLEAN") Boolean isRecursive
    ) throws Exception {
//        JSONObject settingInfo = getConfiguration();
//        JSONObject indexSet = settingInfo.getJSONArray("retrievalModel").getJSONObject(0);
        Config knowledgeBaseConfig = getKnowledgeBaseConfig();
        Config.ProcessRule processRule = knowledgeBaseConfig.getProcessRule();
        // 分段类型   custom:通用; hierarchical:父子分段
        String mode = processRule.getMode();
        Config.RetrievalModel retrievalModel = knowledgeBaseConfig.getRetrievalModel();
        //String HighQualityEmbedding = indexSet.getString("embeddingModel");
        String searchMethod = retrievalModel.getSearchMethod(); //indexSet.getString("searchMethod");
        int topK = retrievalModel.getTopK(); //indexSet.getInt("topK");
        boolean rerankingEnable = retrievalModel.getRerankingEnable();
        String rerankingModel = retrievalModel.getRerankingModel(); //indexSet.getString("rerankingModel");
        //scoreThresholdEnabled  scoreThreshold
        Boolean scoreThresholdEnabled = retrievalModel.getScoreThresholdEnabled(); //indexSet.getBoolean("scoreThresholdEnabled");
        float scoreThreshold = retrievalModel.getScoreThreshold(); //indexSet.getFloat("scoreThreshold");
        LocalStoreInfo localStoreInfo = ThreadLocalUtil.getLocalStoreInfo().clone();
        String abilityCode = localStoreInfo.getAbilityCode();
        String entityCode = localStoreInfo.getEntityCode();
        long startTime = System.currentTimeMillis();
        JSONArray docList= getDocList();
        JSONArray resultDocList = docList.getJSONObject(0).getJSONArray("result");
        ArrayList<String> resDoclist = new ArrayList<>();
        for(int k = 0; k < resultDocList.length(); k++){
            JSONObject res = resultDocList.getJSONObject(k);
            if(res.has("STATUS") && res.getString("STATUS").equals("可用")){
                resDoclist.add(res.getString("UNIQUEID"));
            }
        }
//        String indexingTechnique = "high_quality";//,索引方式 (high_quality:高质量<向量>; economy:经济<关键字>)
        try (DigitalEntityReserver ignored = new DigitalEntityReserver(localStoreInfo)) {
            embeddingSearchService = SpringContextUtil.getBean(EmbeddingSearchService.class);
            Object obj = null;// embeddingSearchService.search(2,query,"vector","chunkvector");
//            ArrayList fileCodeList = new ArrayList<>();
            if (searchMethod.equals("semantic_search")){
//                obj = embeddingSearchService.search(2,query,"vector", VECTOR_TABLE_NAME);

                Map<String, Object> filterCollection = new HashMap<>();
//                filterCollection.put("ability_code", abilityCode);
//                filterCollection.put("entityCode", entityCode);
                filterCollection.put("file_code",resDoclist);
                obj = embeddingSearchService.compoundQuery(topK, query, "vector", VECTOR_TABLE_NAME_PREFIX + entityCode.toLowerCase(), filterCollection);

            } else if (searchMethod.equals("full_text_search")) {
                obj = embeddingSearchService.fullSearch(topK,query,"chunk_text", VECTOR_TABLE_NAME_PREFIX + entityCode.toLowerCase(), resDoclist);
            }else if(searchMethod.equals("hybrid_search")){

            }
            log.info("向量化数据查询：{}", JSON.toJSONString(obj));
            JSONObject object = new JSONObject( obj);
            if(object.has("hits")){
                object = object.getJSONObject("hits");
                JSONArray hits = object.getJSONArray("hits");
                JSONArray hitsResultArr = new JSONArray();
                Set<String> sectionentitycodeSet = new HashSet<>();
                for (int i = 0; i < hits.length(); i++) {
                    JSONObject hit = hits.getJSONObject(i);
                    JSONObject result = new JSONObject();
                    //JSONObject _knn_dist = hit.getJSONObject("_knn_dist");
                    JSONObject source = hit.getJSONObject("source");
                    float score = hit.getFloat("knnDist");
                    String sectionItemSectionEntityCode = source.getString("section_entity_code");
                    if (StrUtil.isBlank(sectionItemSectionEntityCode)) {
                        result.put("chunk_text", source.getString("chunk_text"));
                        result.put("start_offset", source.getInt("start_offset"));
                        result.put("end_offset", source.getInt("end_offset"));
                        result.put("code", source.getString("code"));
                        result.put("full_text_entity_code", source.getString("full_text_entity_code"));
                        result.put("section_entity_code", source.getString("section_entity_code"));
                        result.put("filename", source.getString("filepath"));
                        result.put("score", score);
                        result.put("configuration", new JSONObject(retrievalModel));
                        hitsResultArr.put(result);
                    }
                    else{
                        sectionentitycodeSet.add(sectionItemSectionEntityCode);
                    }
                }

                if (rerankingEnable) {
                    if (Config.ProcessRule.__MODE_HIERARCHICAL.equals(mode) && !sectionentitycodeSet.isEmpty()) {
                        // 父子分段时，只需要段（父块）数据，不需要块数据
                        hitsResultArr.clear();
                        DigitalTwin knowledgeSectionItem = DigitalTwinManager.getInstance().getEntity("KnowledgeSectionItem");
                        //KnowledgeSectionItem knowledgeSectionItem = (KnowledgeSectionItem) KnowledgeSectionItemTwin;
                        for (String sectionEntityCode : sectionentitycodeSet) {
                            if (StrUtil.isBlank(sectionEntityCode)) {
                                continue;
                            }
                            JSONObject result = new JSONObject();
//                        DigitalTwinEntity sectionItemSectionentity = entityMapper.queryEntityByCode(sectionentitycode);
                            LocalStoreInfo localStoreInfo1 = LocalStoreInfo.builder()
                                    .twinCode("KnowledgeSectionItem")
                                    .entityCode(sectionEntityCode)
                                    .serviceCode("getAspectValues")
                                    .abilityCode(abilityCode).build();
                            try (DigitalEntityReserver ignored1 = new DigitalEntityReserver(localStoreInfo1)) {

                                // 获取段条目数据（面）
                                KVCollection kvCollection = new KVCollection();//"PROP_KnowledgeSectionItem"
                                kvCollection.put("propertyName", new BasicString("PROP_KnowledgeSectionItem"));
                                kvCollection.put("aspectPropertyNames", new BasicString("fullTextCode"));
                                DataSet getAspectValues = (DataSet) knowledgeSectionItem.executeService("getAspectValues", kvCollection);

                                String fullTextEntityCode = null;
                                for (KVCollection ochunk : getAspectValues.getData()) {
                                    JSONObject chunk = (JSONObject) ochunk.getValue("data");
                                    result.put("full_text_entity_code", chunk.getString("fullTextCode"));
                                }

                                // 获取全文条目数据（面）
                                if (StrUtil.isNotEmpty(fullTextEntityCode)) {
                                    LocalStoreInfo localStoreInfo2 = LocalStoreInfo.builder()
                                            .twinCode("KnowledgeFullTextItem")
                                            .entityCode(fullTextEntityCode)
                                            .serviceCode("getAspectValues")
                                            .abilityCode(abilityCode).build();
                                    try (DigitalEntityReserver ignored2 = new DigitalEntityReserver(localStoreInfo2)) {
                                        // 获取全文条目面数据
                                        DigitalTwin knowledgeFullTextItem = DigitalTwinManager.getInstance().getEntity("KnowledgeFullTextItem");
                                        KVCollection fullTextParams = new KVCollection();
                                        fullTextParams.put("propertyName", new BasicString("PROP_KnowledgeFullTextItem"));
                                        DataSet fullTextItemAspectValues = (DataSet) knowledgeSectionItem.executeService("getAspectValues", fullTextParams);
                                        for (KVCollection element : fullTextItemAspectValues.getData()) {
                                            JSONObject tempObj = (JSONObject) element.getValue("data");
                                            result.put("filename", tempObj.getString("sourcePath"));
                                        }
                                    }
                                }

                                // 获取块条目数据（面）
                                KVCollection kvCollection1 = new KVCollection();//"PROP_KnowledgeSectionItem"
                                kvCollection1.put("propertyName", new BasicString("PROP_KnowledgeItem"));
                                kvCollection1.put("aspectPropertyNames", new BasicString("content,startOffset,endOffset"));
                                DataSet getAspectValues1 = (DataSet) knowledgeSectionItem.executeService("getAspectValues", kvCollection1);
                                for (KVCollection ochunk : getAspectValues1.getData()) {
                                    JSONObject chunk1 = (JSONObject) ochunk.getValue("data");
                                    result.put("chunk_text", chunk1.getString("content"));
                                    result.put("start_offset", chunk1.getInt("startOffset"));
                                    result.put("end_offset", chunk1.getInt("endOffset"));
                                }
                                result.put("configuration", new JSONObject(retrievalModel));
                                hitsResultArr.put(result);
                            }

                        }
                    }
//                embeddingSearchService.getReranker(query, dataSets);
                    return reRankerModel(query, rerankingModel, topK, hitsResultArr);
                } else {
                    DataSet dataSet = TextReRank.createDataset();
                    for (int i = 0; i < hitsResultArr.length(); i++) {
                        JSONObject hit = hitsResultArr.getJSONObject(i);
                        hit.put("index", i);
                        dataSet.addRow(hit);
                    }
                    return dataSet;
                }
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
        DataSet dataSet = null;//
        if (isRecursive) {
            dataSet = this.getRelationEntityCode("Knowledge_relation", "KnowledgeChunkItem", true, false);
        } else {
            dataSet = this.getRelationEntityCode("Knowledge_relation", "KnowledgeChunkItem", false, false);
        }
        return dataSet;
    }

    //9.删除知识条目//参数支持多选，
    @KLServiceDefinition(code = "deleteKnowledgeItem", name = "删除知识条目", description = "删除知识条目", category = CategoryType.KNOWLEDGEBASE)
    @KLServiceResult(code = "result", name = "删除知识条目", description = "删除知识条目", dataType = "NOTHING")
    public void deleteKnowledgeItem(
            @KLServiceParameter(code = "entityCodes", name = "entityCodes", description = "entityCodes", dataType = "STRING") String entityCodes
    ) throws Exception {
        //根据entityCodes 删除实体，然后发送删除事件   调用的这个方法是批量删除实体，entityCodes 中每个entityCode之间用逗号隔开。
        //先删除知识条目关系，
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
        gainKnowledgeFromDoc(filePath);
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
    public static class Config {
        public static final String _PROCESS_RULE = "processRule";
        public static final String _PRE_PROCESSING_RULES = "preProcessingRules";
        public static final String _INDEX_RULE = "indexRule";
        public static final String _RETRIEVAL_MODEL = "retrievalModel";


        private ProcessRule processRule;
        private PreProcessingRules preProcessingRules;
        private IndexRule indexRule;
        private RetrievalModel RetrievalModel;

        /**
         * 知识库配置-分段设置
         */
        @Setter
        @Getter
        public static class ProcessRule {
            public static final String _MODE = "mode";
            public static final String _SEGMENTATION_MAX_TOKENS = "segmentationMaxTokens";
            public static final String _SEGMENTATION_SEPARATOR = "segmentationSeparator";
            public static final String _SEGMENTATION_CHUNK_OVERLAP = "segmentationChunkOverlap";
            public static final String _PARENT_MODE = "parentMode";
            public static final String _SUBCHUNK_SEGMENTATION_SEPARATOR = "subchunkSegmentationSeparator";
            public static final String _SUBCHUNK_SEGMENTATION_MAX_TOKENS = "subchunkSegmentationMaxTokens";

            // custom:通用; hierarchical:父子分段
            public static final String __MODE_CUSTOM = "custom";
            public static final String __MODE_HIERARCHICAL = "hierarchical";
            // 父块作用上下文 (paragraph:段落; full-doc:全文;)
            public static final String __PARENT_MODE_PARAGRAPH = "paragraph";
            public static final String __PARENT_MODE_FULL_DOC = "full-doc";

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
        public static class PreProcessingRules {
            public static final String _REMOVE_EXTRA_SPACES = "removeExtraSpaces";
            public static final String _REMOVE_URLS_EMAILS = "removeUrlsEmails";

            private Boolean removeExtraSpaces;
            private Boolean removeUrlsEmails;
        }

        /**
         * 知识库配置-索引方式
         */
        @Setter
        @Getter
        public static class IndexRule {
            public static final String _INDEXING_TECHNIQUE = "indexingTechnique";
            public static final String _EMBEDDING_MODEL = "embeddingModel";

            // 索引方式 (high_quality:高质量<向量>; economy:经济<关键字>)
            public static final String __INDEXING_TECHNIQUE_HIGH_QUALITY = "high_quality";
            public static final String __INDEXING_TECHNIQUE_ECONOMY = "economy";

            private String indexingTechnique;
            private String embeddingModel;
        }

        /**
         * 知识库配置-检索设置
         */
        @Setter
        @Getter
        public static class RetrievalModel {
            public static final String _SEARCH_METHOD = "searchMethod";
            public static final String _RERANKING_ENABLE = "rerankingEnable";
            public static final String _TOP_K = "topK";
            public static final String _SCORE_THRESHOLD_ENABLED = "scoreThresholdEnabled";
            public static final String _SCORE_THRESHOLD = "scoreThreshold";
            public static final String _VECTOR_WEIGHT = "vectorWeight";
            public static final String _KEYWORD_WEIGHT = "keywordWeight";
            public static final String _RERANKING_MODEL = "rerankingModel";

            // 检索方式 (semantic_search:向量; full_text_search:全文; hybrid_search:混合;)
            public static final String __SEARCH_METHOD_SEMANTIC_SEARCH = "semantic_search";
            public static final String __SEARCH_METHOD_FULL_TEXT_SEARCH = "full_text_search";
            public static final String __SEARCH_METHOD_HYBRID_SEARCH = "hybrid_search";

            private String searchMethod;
            private Boolean rerankingEnable;
            private Integer topK;
            private Boolean scoreThresholdEnabled;
            private Float scoreThreshold;
            private Float vectorWeight;
            private Float keywordWeight;
            private String rerankingModel;
        }
    }

}

