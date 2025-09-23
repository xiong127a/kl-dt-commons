package com.zb.kl.kldtskeleton.skeleton;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntity;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntityAlignment;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntityConfig;
import com.zb.kl.kldtcommons.entity.dto.DataBaseTableInfo;
import com.zb.kl.kldtmetadata.metadata.AspectDefinition;
import com.zb.kl.kldtmetadata.metadata.FieldDefinition;
import com.zb.kl.kldtmetadata.metadata.PropertyDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLDigitalTwin;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceParameter;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceResult;
import com.zb.kl.kldtmetadata.types.*;
import com.zb.kl.kldtmetadata.types.basictypes.IBasicType;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtmetadata.utils.JSONUtilities;
import com.zb.kl.kldtppp.entity.dto.ColumnDefinition;
import com.zb.kl.kldtppp.entity.dto.ColumnValue;
import com.zb.kl.kldtppp.entity.dto.TableData;
import com.zb.kl.kldtppp.manticoresearch.EmbeddingSearchService;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystem;
import com.zb.kl.kldtskeleton.entity.LocalStoreInfo;
import com.zb.kl.kldtskeleton.llm.Message;
import com.zb.kl.kldtskeleton.managers.DigitalSystemManager;
import com.zb.kl.kldtskeleton.managers.DigitalTwinManager;
import com.zb.kl.kldtskeleton.mapper.DigitalTwinEntityAlignmentMapper;
import com.zb.kl.kldtskeleton.mapper.DigitalTwinEntityMapper;
import com.zb.kl.kldtskeleton.skeleton.agent.AIAgent;
import com.zb.kl.kldtskeleton.utils.DigitalEntityReserver;
import com.zb.kl.kldtskeleton.utils.JsonOptimizer;
import com.zb.kl.kldtskeleton.utils.SpringContextUtil;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @Author: wyt
 * @CreateTime: 2025-08-27  18:17
 * @Description: TODO
 */
@Slf4j
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
@KLDigitalTwin(code = "TextExtract", name = "文本抽取", description = "文本抽取")
public class TextExtract extends AIAgent {

    private static final String vectorTableName = "digital_twin_entity";
    private static final String queryField = "entityId,entityCode,entityName,twinCode";
    private static final List<String> vectorFieldName = List.of("abilityCode","entityId","entityCode","entityName","twinId","twinCode","twinName","organizationId","organizationCode","attributes","entityAttributesVector-float_vector");
    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final DigitalTwinEntityMapper entityMapper = SpringContextUtil.getBean(DigitalTwinEntityMapper.class);
    private static final EmbeddingSearchService searchService = SpringContextUtil.getBean(EmbeddingSearchService.class);
    private static final DigitalTwinEntityAlignmentMapper alignmentMapper = SpringContextUtil.getBean(DigitalTwinEntityAlignmentMapper.class);

    @KLServiceDefinition(code = "extractEntitiesAndRelations", name = "提取实体和关系", description = "从文本中提取实体和关系", category = CategoryType.AGENT)
    @KLServiceResult(code = "result", name = "执行结果", description = "向量结果", dataType = "Json_Array")
    public JSONArray extractEntitiesAndRelations(
            @KLServiceParameter(code = "knowledgeId", name = "知识条目id", description = "知识条目id", dataType = "STRING", extraInfos = {"isRequired:false"}) String knowledgeId,
            @KLServiceParameter(code = "texts", name = "文本数组", description = "文本字符串数组", dataType = "STRING_ARRAY", extraInfos = {"isRequired:true"}) List<String> texts,
            @KLServiceParameter(code = "twinCodes", name = "本体code", description = "本体code", dataType = "STRING_ARRAY", extraInfos = {"isRequired:true"}) List<String> twinCodes){
        if(texts == null || texts.isEmpty()){
            throw new StatusCodeException(StatusCode.E_INVALID_PARAM, "texts is null");
        }
        if(twinCodes == null || twinCodes.isEmpty()){
            throw new StatusCodeException(StatusCode.E_INVALID_PARAM, "twinCodes is null");
        }
        LocalStoreInfo storeInfo = ThreadLocalUtil.getLocalStoreInfo();
        if (storeInfo == null) {
            throw new StatusCodeException(StatusCode.E_LACK_PARAMS, "LocalStoreInfo is null");
        }
        if(StrUtil.isEmpty(knowledgeId)){
            knowledgeId = String.valueOf(IdUtil.getSnowflakeNextId());
        }
//        // 当前实体
//        DigitalTwinEntity entity = entityMapper.queryEntityByCode(storeInfo.getEntityCode());
//        if (entity == null) {
//            throw new StatusCodeException(StatusCode.E_NOT_FOUND, "实体不存在");
//        }
//        // 判断当前 组织实体 的 本体 是否为 知识图谱
//        DigitalTwinEntity organization = entityMapper.selectById(entity.getOrganizationId());
//        if(!"KnowledgeGraph".equals(organization.getTwinCode())){
//            throw new StatusCodeException(StatusCode.E_NOT_FOUND, "实体所属组织不是知识图谱");
//        }
//        // 获取知识图谱的 本体配置
//        DigitalTwinEntityConfig knowledgeGraphConfig = entityConfigMapper.getByEntityCode(organization.getEntityCode());
//        if(knowledgeGraphConfig == null || StringUtils.isBlank(knowledgeGraphConfig.getConfigInfo())){
//            throw new StatusCodeException(StatusCode.E_NOT_FOUND, "知识图谱配置信息不存在");
//        }

        // 替换提示词中 entities -> enum 下的所有本体
        // 获取事件中 数据表所有的列名


        DigitalTwinEntityConfig configuration = entityConfigMapper.getByEntityCode(storeInfo.getEntityCode());
        if (configuration == null || StringUtils.isBlank(configuration.getConfigInfo())) {
            throw new StatusCodeException(StatusCode.E_INVALID_PARAM, "Configuration is null");
        }

        JSONObject settingInfo = new JSONObject(configuration.getConfigInfo());

        if (!settingInfo.has("prompt") || settingInfo.getJSONArray("prompt").isEmpty()) {
            throw StatusCodeException.error(StatusCode.E_NOT_FOUND, String.format("该实体[%s] 没有prompt节点", ThreadLocalUtil.getEntityCode()));
        }
        JSONObject jsonPrompt = settingInfo.getJSONArray("prompt").getJSONObject(0);
        // 获取系统提示词
        String systemPrompt = jsonPrompt.getString("systemPrompt");

        // key 属性名 value 属性定义
        Map<String, Map<String, List<PropertyDefinition>>> propMap = new HashMap<>();
        // 数据表模型
        Map<String, Map<String, AspectModel>> dataTableMap = new HashMap<>();
        ArrayNode requiredArray = objectMapper.createArrayNode();
        for(String twinCode : twinCodes){
            // 获取事件本体
            DigitalTwin digitalTwin = DigitalTwinManager.getInstance().getEntity(twinCode);
            if (null == digitalTwin) {
                log.error("没有当前本体 DT_MilitaryIncident");
                throw new RuntimeException("没有当前本体 DT_MilitaryIncident");
            }
            if(digitalTwin.getPropName2AspectCollection() == null){
                log.error("DT_MilitaryIncident 没有属性");
                throw new RuntimeException("DT_MilitaryIncident 没有属性");
            }
            Map<String, List<PropertyDefinition>> propertieMap = new HashMap<>();
            Map<String, AspectModel> dataTableModelMap = new HashMap<>();

            // 根据事件 属性 动态生成json schema
            for(BaseAspectModel aspectModel : digitalTwin.getPropName2AspectCollection().values()){
                // 数据表、内置属性 跳过
                if(AspectType.DATA_TABLE.getName().equals(aspectModel.getCategory()) || OriginType.UserDef.equals(aspectModel.getOrigin())){
                    continue;
                }
                AspectModel model = (AspectModel) aspectModel;
                AspectDefinition def = model.getAspectDefinition();
                if(def == null){
                    log.error("extractEntitiesAndRelations -> AspectDefinition is null");
                    continue;
                }
                List<PropertyDefinition> properties = def.getProperties();
                if(properties == null || properties.isEmpty()){
                    log.error("extractEntitiesAndRelations -> properties is null");
                    continue;
                }
                ObjectNode schema = generateEventSchema(model.getCode(), model.getDescription(), properties);
                requiredArray.add(schema);

                dataTableModelMap.put(model.getCode(), model);
                propertieMap.put(model.getCode(), properties);
            }
            propMap.put(twinCode, propertieMap);
            dataTableMap.put(twinCode, dataTableModelMap);
        }

        LocalStoreInfo localStoreInfo = null;
        try {
            // 输出美化后的 JSON
            String json = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(requiredArray);
            // 在文本中查找 "schema": 并插入 JSON 对象
            systemPrompt = injectSchemaToJson(systemPrompt, json);
            // 拷贝 LocalStoreInfo
            localStoreInfo = ThreadLocalUtil.getLocalStoreInfo().clone();
        }catch (JsonProcessingException e){
            log.error("extractEntitiesAndRelations -> writeValueAsString error", e);
        } catch (CloneNotSupportedException e) {
            log.error("extractEntitiesAndRelations -> LocalStoreInfo error", e);
            throw new RuntimeException(e);
        }

        // 获取LLM数据源
        String llmCode = settingInfo.getJSONArray("datasource").getJSONObject(0).getString("vllmDatasource");
        DigitalSystem<?, ?> llmDigitalSystem = DigitalSystemManager.getInstance().getEntity(llmCode);
        if(llmDigitalSystem == null){
            throw StatusCodeException.error(StatusCode.E_NOT_FOUND, String.format("数据源实例[id=%s]不存在，请检查数据源实例初始化逻辑", llmCode));
        }

        int size = texts.size();
        final String systemPromptFinal = systemPrompt;
        final LocalStoreInfo localStoreInfoFinal = localStoreInfo;
        System.out.println(systemPromptFinal);

        List<CompletableFuture<LLMResult>> futures = new ArrayList<>(size);
        for (String text : texts) {
            // 异步执行大模型
            CompletableFuture<LLMResult> future = CompletableFuture.supplyAsync(() -> processSingleText(text, systemPromptFinal, llmDigitalSystem, localStoreInfoFinal));
            futures.add(future);
        }
        try {
            CompletableFuture<Void> allFutures = CompletableFuture.allOf(
                    futures.toArray(new CompletableFuture[0])
            );
            // 设置超时时间，避免长时间阻塞
            allFutures.get(600, TimeUnit.SECONDS);
            // 获取所有结果
            List<LLMResult> results = futures.stream()
                    .map(CompletableFuture::join) // 此时不会阻塞，因为所有任务已完成
                    .toList();
//            List<LLMResult> results = listD();

            JSONArray resultArray = new JSONArray();
            for(LLMResult textStr : results){
                // 提取 JSON
                JsonNode jsonNode = extractJson(textStr.qaContent);

                JSONObject result = new JSONObject();
                result.put("knowledgeId", knowledgeId);
                result.put("knowledgeContent", textStr.txt);
                resultArray.put(result);
                for(Iterator<Map.Entry<String, JsonNode>> fields = jsonNode.fields(); fields.hasNext();){
                    Map.Entry<String, JsonNode> entry = fields.next();
                    String key = entry.getKey();
                    JsonNode value = entry.getValue();
                    // 拼接表名 DTB_PROP_EVENT_DT_MILITARYINCIDENT
//                    String propCode = "DTB_" + key + "_" + digitalTwin.getCode();
                    System.out.println("key = "+key);
                    String twinCode = null;
                    // 查找最后一个 DT_ 的位置
                    int dtIndex = key.lastIndexOf("DT_");
                    if (dtIndex != -1) {
                        twinCode = key.substring(dtIndex);
                    }
                    Map<String, AspectModel> tableModelMap = dataTableMap.get(twinCode);
                    AspectModel dataTableModel = tableModelMap.get(key);
                    if(dataTableModel == null || propMap.get(twinCode) == null){
                        continue;
                    }
                    // 属性定义集合
                    Map<String, List<PropertyDefinition>> propertiesMap = propMap.get(twinCode);
                    List<PropertyDefinition> properties = propertiesMap.get(key);
                    Map<String, PropertyDefinition> propCodeMap = properties.stream().collect(Collectors.toMap(PropertyDefinition::getCode, Function.identity()));

                    JSONArray jsonArray = new JSONArray();
                    for (Iterator<JsonNode> it = value.elements(); it.hasNext(); ) {
                        JsonNode node = it.next();
                        // 解析字段
                        JSONObject jsonNodeConvert = parseJsonObjectFields(node, propCodeMap);
                        if(jsonNodeConvert != null){
                            jsonArray.put(jsonNodeConvert);
                        }
                    }
                    result.put(key, jsonArray);
                }
            }
            System.out.println("*********************************************************");
            System.out.println(resultArray);
            return resultArray;
        }catch (Exception e) {
            log.error("任务执行异常", e);
            throw StatusCodeException.error(StatusCode.E_INTERNAL_ERROR, "任务执行异常", e);
        }
    }

    /**
     * 文本 抽取实体和关系 并 解析
     */
    public LLMResult processSingleText(String text, String systemPrompt, DigitalSystem<?, ?> llmDigitalSystem, LocalStoreInfo localStoreInfo){
        List<Message> requestLlmMessages = new ArrayList<>();
        requestLlmMessages.add(new Message().setRole("system").setContent(systemPrompt));
        requestLlmMessages.add(new Message().setRole("user").setContent(text));
        KVCollection params = new KVCollection();
        try {
            ThreadLocalUtil.setLocalStoreInfo(localStoreInfo);
            params.setStringValue("content", JSON.toJSONString(requestLlmMessages));
            DataSet dataSet = (DataSet) llmDigitalSystem.executeService("chatNoStreamOrigin", params);
            if (null == dataSet.getFirstRow() || dataSet.getFirstRow().isEmpty()) {
                log.error("AIAgent思考出错，大模型返回数据为空\\n");
                throw StatusCodeException.error(StatusCode.E_INTERNAL_ERROR, "AIAgent思考出错，大模型返回数据为空");
            }

            Object value = dataSet.getFirstRow().getValue("result");
            if (value == null) {
                throw StatusCodeException.error(StatusCode.E_INTERNAL_ERROR, "大模型返回结果字段为空");
            }
            JSONObject llmResponseJSON = JSONUtilities.readJSON(value.toString());
//            log.info("大模型返回数据{}", llmResponseJSON.toString());

            JSONObject choice = llmResponseJSON.optJSONArray("choices")
                    .optJSONObject(0);
            if (choice == null) { // 新增choice校验
                throw StatusCodeException.error(StatusCode.E_INTERNAL_ERROR, "大模型返回choice格式异常");
            }

            JSONObject messageJSONObject = choice.optJSONObject("message");
            String content = messageJSONObject.optString("content");
            // 去掉```xml及其以后得内容
            String qaContent;
            if (!content.contains("```xml")) {
                qaContent = content;
            } else {
                qaContent = content.substring(0, content.indexOf("```xml"));
            }
            System.out.println(qaContent);
            return new LLMResult(qaContent, text);
        } catch (Exception e) {
            log.error("处理文本时出错: {}", text, e);
            throw new RuntimeException(e);
        }finally {
            ThreadLocalUtil.clear();
        }
    }

    record LLMResult(String qaContent, String txt) {
    }

    /**
     * 动态生成 JSON Schema
     */
    public ObjectNode generateEventSchema( String title, String titleDesc, List<PropertyDefinition> definitions) {

        ObjectNode schema = objectMapper.createObjectNode();

        schema.put("title", title);
        schema.put("description", titleDesc);
        schema.put("type", "object");

        ObjectNode properties = objectMapper.createObjectNode();
        ArrayNode requiredArray = objectMapper.createArrayNode();

        for (PropertyDefinition property : definitions) {
            if("Attr_knowledgeId".equals(property.getCode()) || "Attr_knowledgeContent".equals(property.getCode())){
                continue;
            }
            ObjectNode field = objectMapper.createObjectNode();
            String proDesc = property.getDescription();
            field.put("description", proDesc);
            String dataType = property.getDataType();
            field.put("type", dataType);
            if(proDesc.contains("enum")){
                // 移除所有enum相关内容
                String cleaned = removeAllEnumContent(proDesc);
                field.put("description", cleaned);
                // 提取枚举值
                List<String> enums = extractEnumValuesFlexible(proDesc);
                ArrayNode enumArray = objectMapper.createArrayNode();
                for (String value : enums) {
                    enumArray.add(value);
                }
                field.set("enum", enumArray);
            }
            if(proDesc.contains("enumFlag")){
                field.put("description", proDesc.replaceAll("enumFlag", ""));
                // 需要动态替换，先暂时写死
                ArrayNode enumArray = objectMapper.createArrayNode();
                enumArray.add("政治人物");
                enumArray.add("地区");
                enumArray.add("政府机构");
                enumArray.add("国家");
                field.set("enum", enumArray);
            }
            if("float".equalsIgnoreCase(dataType) || "double".equalsIgnoreCase(dataType) || "int".equalsIgnoreCase(dataType) || "long".equalsIgnoreCase(dataType)){
                field.put("type", "string");
                Optional<double[]> range = extractRange(proDesc);
                if (range.isPresent()) {
                    double[] values = range.get();
                    field.put("minimum", values[0]);
                    field.put("maximum", values[1]);
                }
            }
            properties.set(property.getCode(), field);

            requiredArray.add(property.getCode());
        }
        schema.set("properties", properties);
        schema.set("required", requiredArray);

        return schema;
    }

    /**
     * 提取字符串中的取值范围数字
     * @param input 输入字符串
     * @return 包含最小值和最大值的数组，如果不包含取值范围则返回空Optional
     */
    public static Optional<double[]> extractRange(String input) {
        if (input == null || input.trim().isEmpty()) {
            return Optional.empty();
        }

        // 正则表达式匹配 "取值范围为X到Y" 的模式
        String regex = "取值范围为\\s*([0-9.]+)\\s*到\\s*([0-9.]+)";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(input);

        if (matcher.find()) {
            try {
                double min = Double.parseDouble(matcher.group(1));
                double max = Double.parseDouble(matcher.group(2));
                return Optional.of(new double[]{min, max});
            } catch (NumberFormatException e) {
                // 数字格式错误，返回空
                return Optional.empty();
            }
        }

        return Optional.empty();
    }

    /**
     * 在文本中查找 "schema": 并插入 JSON 对象
     */
    private static String injectSchemaToJson(String template, String schemaJsonStr) {
        // 匹配 "schema": （可能有空格），后面跟任意内容直到换行或 EOF
        String regex = "\"schema\"\\s*:\\s*[^\\r\\n]*(?:[\\r\\n]+|$)";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(template);

        StringBuilder result = new StringBuilder();
        if (matcher.find()) {
            // 替换为 "schema": { ... }
            // 使用 quoteReplacement 对替换字符串进行转义
            matcher.appendReplacement(result, Matcher.quoteReplacement("\"schema\": " + schemaJsonStr + "\n"));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    /**
     * 从大模型返回的混合文本中提取 JSON
     *
     * @param text 大模型返回的完整文本
     * @return 提取出的 JsonNode，如果失败则抛出异常
     */
    public static JsonNode extractJson(String text) {
        // 正则：匹配 ```json{...}``` 或 ```{...}```
        // 支持换行，DOTALL 模式让 . 匹配换行符
        String regex = "```(?:json)?[\\s\\n]*([\\{\\[][\\s\\S]*?[\\}\\]])[\\s\\n]*```";
        Pattern pattern = Pattern.compile(regex, Pattern.DOTALL);
        Matcher matcher = pattern.matcher(text);

        if (matcher.find()) {
            String jsonStr = matcher.group(1).trim(); // 提取 { ... } 部分
            // 先尝试清理JSON字符串
            jsonStr = cleanJsonString(jsonStr);
            try {
                return objectMapper.readTree(jsonStr); // 解析为 JsonNode
            } catch (JsonProcessingException e) {
                throw new RuntimeException("提取的 JSON 不合法: " + e.getMessage(), e);
            }
        } else {
            throw new RuntimeException("未找到 JSON 代码块");
        }
    }

    /**
     * 清理JSON字符串的辅助方法
     * @param jsonStr
     * @return
     */
    private static String cleanJsonString(String jsonStr) {
        if (jsonStr == null || jsonStr.isEmpty()) {
            return jsonStr;
        }

        String cleaned = jsonStr;

        try {
            // 1. 专门修复你的问题：resta": "0.0" -> "resta": "0.0"
            // 精确匹配字段名后直接跟引号的情况
            cleaned = cleaned.replaceAll("([,{]\\s*)([a-zA-Z_][a-zA-Z0-9_]*)\"\\s*:", "$1\"$2\":");

            // 修复键名前缺少引号的情况：{key: -> {"key":
            cleaned = cleaned.replaceAll("([,{]\\s*)([a-zA-Z0-9_\\u4e00-\\u9fa5][a-zA-Z0-9_\\u4e00-\\u9fa5]*)(\\s*:)", "$1\"$2\"$3");

            // 2. 修复值格式问题
            // 修复双冒号问题
            cleaned = cleaned.replaceAll("::", ":");

            // 修复特殊字符前缀：:_地区 -> "地区"
            cleaned = cleaned.replaceAll(":\\s*[_/\\\\]([^,}\\]\\s\"]+)", ": \"$1\"");

            // 修复未加引号的字符串值
            cleaned = cleaned.replaceAll(":\\s*([\\u4e00-\\u9fa5a-zA-Z][\\u4e00-\\u9fa5a-zA-Z0-9.-]*)(?=\\s*[,}\\]])", ": \"$1\"");

            // 3. 修复结构问题
            // 修复尾随逗号
            cleaned = cleaned.replaceAll(",\\s*\\}", "}");
            cleaned = cleaned.replaceAll(",\\s*\\]", "]");

            // 修复多余的空格
            cleaned = cleaned.replaceAll("\\s+", " ");

            // 修复多余的转义
            cleaned = cleaned.replaceAll("\\\\\\\"", "\"");

            return cleaned.trim();

        } catch (Exception e) {
            System.err.println("JSON清理过程中出现错误: " + e.getMessage());
            System.err.println("原始JSON片段: " + jsonStr.substring(0, Math.min(100, jsonStr.length())));
            return jsonStr;
        }
    }

    /**
     * 解析JSON对象中的字段
     * @param jsonNode JSON对象
     */
    public JSONObject parseJsonObjectFields(JsonNode jsonNode, Map<String, PropertyDefinition> propCodeMap) {
        if (jsonNode != null && jsonNode.isObject()) {
            JSONObject data = new JSONObject();
            Iterator<Map.Entry<String, JsonNode>> fields = jsonNode.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> field = fields.next();
                String key = field.getKey();
                // 判断 json 字段是否在 columnSet 中
                if(propCodeMap.get(key) == null){
                    continue;
                }
                JsonNode value = field.getValue();
                // 根据值的类型进行不同处理
                if (value.isArray()) {
                    // 可以进一步遍历数组
//                    entities = parseJsonArray(value);
                } else if (value.isObject()) {
                    // 可以递归处理嵌套对象
//                    parseJsonObjectFields(value, columnSet);
                } else if (value.isNull()) {
                    System.out.println(key + " = null");
                }else{
                    String dataType = propCodeMap.get(key).getDataType();
                    DataType dy = DataType.fromFriendlyName(dataType);
                    try {
                        IBasicType basicType = DataType.convertToPrimitive(value.asText(), dy);
                        data.put(key, basicType.getValue());
                    }catch (Exception e){
                        log.warn("数据类型转换异常, propertyName: {}, value: {}, dataType: {}", key, value.asText(), dataType);
                    }
                }
            }
            return data;
        }
        return null;
    }
    /**
     * 解析JSON数组中的元素
     * @param jsonArray JSON数组
     */
    public JSONArray parseJsonArray(JsonNode jsonArray) {
        if (jsonArray != null && jsonArray.isArray()) {
            JSONArray entityArray = new JSONArray();
            for (int i = 0; i < jsonArray.size(); i++) {
                JsonNode item = jsonArray.get(i);
                if (item.isObject()) {
                    Iterator<Map.Entry<String, JsonNode>> fields = item.fields();
                    while (fields.hasNext()) {
                        Map.Entry<String, JsonNode> field = fields.next();
                        JSONObject entity = new JSONObject();
                        entity.put(field.getKey(), field.getValue().asText());
                    }
                }
            }
            return entityArray;
        }
        return null;
    }

    /**
     * 最灵活的enum提取方法
     * @param input 输入字符串
     * @return enum值的列表
     */
    public List<String> extractEnumValuesFlexible(String input) {
        if (input == null) return List.of();

        // 支持：enum=[...], enum[...], enum = [...], enum [...], 甚至省略enum关键字
        Pattern pattern = Pattern.compile("(?:enum\\s*[=\\s]?\\s*|)(\\[[^\\]]*\\])");
        Matcher matcher = pattern.matcher(input);

        if (matcher.find()) {
            String bracketContent = matcher.group(1);
            // 移除方括号
            String values = bracketContent.substring(1, bracketContent.length() - 1);
            return Arrays.asList(values.split("\\s*,\\s*"));
        }

        return List.of();
    }

    /**
     * 移除所有enum相关内容
     * @param input 输入字符串
     * @return 清理后的字符串
     */
    public String removeAllEnumContent(String input) {
        if (input == null) return null;
        // 移除enum=[...]或enum[...]格式的内容
        return input.replaceAll("enum\\s*[=\\s]?\\s*\\[[^\\]]*\\]", "").trim();
    }

    @KLServiceDefinition(code = "similarityDetection", name = "实体相似性检测", description = "实体相似性检测", category = CategoryType.AGENT)
    @KLServiceResult(code = "result", name = "执行结果", description = "执行结果", dataType = "NOTHING")
    public void similarityDetection(){
        LambdaQueryWrapper<DigitalTwinEntity> qw = new LambdaQueryWrapper<>();
        qw.eq(DigitalTwinEntity::getAudit, 1);
        List<DigitalTwinEntity> entitieList = entityMapper.selectList(qw);
        if(entitieList == null || entitieList.isEmpty()){
            return;
        }
        // 创建向量表
        createVectorizerTable();

        Map<String, DigitalTwinEntity> entityMap = new HashMap<>();
        // 添加向量数据
        for(DigitalTwinEntity entity : entitieList){
            TableData tableData = new TableData();
            List<ColumnValue> documentData = new ArrayList<>();
            tableData.setDocumentData(documentData);
            tableData.setTableName(vectorTableName);
            // 添加列数据
            addColumnValue(tableData, entity);
            // 获取孪生体实例对象
            DigitalTwin digitalTwin = DigitalTwinManager.getInstance().getEntity(entity.getTwinCode());
            if (null == digitalTwin) {
                log.error("实体相似性检测1 没有当前孪生体 {}", entity.getTwinCode());
                continue;
            }
            if(digitalTwin.getProperties() == null){
                log.error("实体相似性检测 孪生体 {} 属性为空", entity.getTwinCode());
                continue;
            }
            // 实体属性添加向量库
            entityPropToVector(entity, digitalTwin, tableData);
            entityMap.put(entity.getId(), entity);
        }
        Set<String> entityIdSet = new HashSet<>();
        LambdaQueryWrapper<DigitalTwinEntityAlignment> alignmentQW = new LambdaQueryWrapper<>();
        for(Map.Entry<String, DigitalTwinEntity> entry : entityMap.entrySet()){
            DigitalTwinEntity entity = entry.getValue();
            if(entityIdSet.contains(entity.getId())){
                continue;
            }

            DigitalTwin digitalTwin = DigitalTwinManager.getInstance().getEntity(entity.getTwinCode());
            if (null == digitalTwin) {
                log.error("实体相似性检测2 没有当前孪生体 {}", entity.getTwinCode());
                continue;
            }

            Map<String, String> attrEntity = new HashMap<>();
            Set<String> idList = new HashSet<>();
            List<String> attributes = new ArrayList<>();
            JSONObject properties = entityPropToVector(entity, digitalTwin, null);
            String matchStr = properties.toString();
            Map<String, Object> filterCollection = new HashMap<>();
            filterCollection.put("abilityCode", entity.getAbilityCode());
            filterCollection.put("twinCode", entity.getTwinCode());
//            filterCollection.put("organizationCode", entity.getOrganizationCode());
            System.out.println("matchStr = "+matchStr);
            Object obj = searchService.compoundQuery(10, matchStr, "entityAttributesVector", vectorTableName, filterCollection);
            System.out.println("向量结果 = "+ obj);
            List<JSONObject> hitsList = filterByKnnDistance(obj);
            if(hitsList.isEmpty()){
                continue;
            }
            for(JSONObject hit : hitsList){
                JSONObject source = hit.getJSONObject("source");
                attributes.add(source.getString("attributes"));
                idList.add(source.getString("entityid"));
                attrEntity.put(source.getString("attributes"), source.getString("entityid"));
            }

            idList.add(entity.getId());
            // 如果召回的实体只有一个，那么这个就是主实体，不用再重排序
            if(idList.size() == 1 && entity.getId().equals(idList.iterator().next())){
                alignmentQW.eq(DigitalTwinEntityAlignment::getTargetEntityId, idList.iterator().next());
                DigitalTwinEntityAlignment alignment = alignmentMapper.selectOne(alignmentQW);
                if(alignment == null){
                    alignment = new DigitalTwinEntityAlignment();
                    alignment.setId(String.valueOf(IdUtil.getSnowflakeNextId()));
                    alignment.setTargetEntityId(entity.getId());
                    alignment.setTargetEntityCode(entity.getEntityCode());
                    alignment.setTargetEntityName(entity.getEntityName());
                    alignment.setTwinId(entity.getTwinId());
                    alignment.setTwinCode(entity.getTwinCode());
                    alignment.setTwinName(entity.getTwinName());
                    alignment.setStatusFlag("1");
                    alignmentMapper.insert(alignment);
                }
                alignmentQW.clear();
                continue;
            }

            // 查询被召回的实体 有没有主实体
            alignmentQW.in(DigitalTwinEntityAlignment::getTargetEntityId, idList);
            List<DigitalTwinEntityAlignment> alignmentList = alignmentMapper.selectList(alignmentQW);
            alignmentQW.clear();
            String result = searchService.getReranker(matchStr, attributes);
            System.out.println("重排序结果："+ result);
            JSONObject resJson = new JSONObject( result);
            if(resJson.has("results")){
                // 将JSONArray转换为List进行排序
                List<JSONObject> resultsList = new ArrayList<>();
                JSONArray array = resJson.getJSONArray("results");
                for (int i = 0; i < array.length(); i++) {
                    JSONObject d = array.getJSONObject(i);
                    resultsList.add(d);
                }

                // 使用Stream API排序，按relevance_score（评分）降序排列（最大的在第一个）
                resultsList = resultsList.stream()
                        .sorted(Comparator.comparingDouble((JSONObject j) -> j.getDouble("relevance_score")).reversed())
                        .toList();

                // 如果存在主实体，则直接更新数据
                if(alignmentList != null && !alignmentList.isEmpty()){
                    DigitalTwinEntityAlignment alignment = null;
                    Map<String, DigitalTwinEntityAlignment> map = alignmentList.stream().collect(Collectors.toMap(DigitalTwinEntityAlignment::getTargetEntityId, Function.identity()));
                    // 遍历排序好的数据，找到第一个匹配的
                    for(JSONObject d : resultsList){
                        String  text = d.getJSONObject("document").getString("text");
                        JSONObject txtJson = new JSONObject(text);
                        // 怎么通过 txtJson 属性获取实体ID

                        String id = attrEntity.get(txtJson.toString());
                        if(alignment == null && map.containsKey(id)){
                            alignment = map.get(id);
                            entityIdSet.add(id);
                        }
                    }
                    if(alignment != null){
                        JSONArray fArray;
                        Set<String> idSet = new HashSet<>();
                        // 取出待融合实体
                        String entityBlend = alignment.getEntityBlend();
                        if(StrUtil.isEmpty(entityBlend)){
                            fArray = new JSONArray();
                        }else{
                            fArray = new JSONArray(entityBlend);
                            for(int i = 0; i < fArray.length(); i++){
                                JSONObject f = fArray.getJSONObject(i);
                                idSet.add(f.getString("entityId"));
                            }
                        }
                        for(JSONObject d : resultsList){
                            String  text = d.getJSONObject("document").getString("text");
                            JSONObject txtJson = new JSONObject(text);
                            String id = attrEntity.get(txtJson.toString());
                            // 过滤掉主实体 以及 已存在的待融合实体
                            if(alignment.getTargetEntityId().equals(id) || map.containsKey(id) || idSet.contains(id)){
                                continue;
                            }
                            JSONObject fObj = new JSONObject();
                            DigitalTwinEntity fEntity = entityMap.get(id);
                            fObj.put("entityId", fEntity.getId());
                            fObj.put("entityCode", fEntity.getEntityCode());
                            fObj.put("entityName", fEntity.getEntityName());
                            fArray.put(fObj);
                            entityIdSet.add(id);
                        }
                        alignment.setEntityBlend(fArray.toString());
                        alignmentMapper.updateById(alignment);
                        continue;
                    }
                }
                JSONObject firstResult = resultsList.get(0);
                String  text = firstResult.getJSONObject("document").getString("text");
//                JSONObject txtJson = new JSONObject(text);
//                String pId = txtJson.getString("entityId");
                String pId = attrEntity.get(text);
                DigitalTwinEntity pEntity = entityMap.get(pId);
                entityIdSet.add(pId);
                DigitalTwinEntityAlignment alignment = new DigitalTwinEntityAlignment();
                alignment.setTargetEntityId(pId);
                alignment.setTargetEntityCode(pEntity.getEntityCode());
                alignment.setTargetEntityName(pEntity.getEntityName());
                alignment.setTwinId(entity.getTwinId());
                alignment.setTwinCode(entity.getTwinCode());
                alignment.setTwinName(entity.getTwinName());
                JSONArray fArray = new JSONArray();
                for(String id : idList){
                    JSONObject fObj = new JSONObject();
                    DigitalTwinEntity fEntity = entityMap.get(id);
                    fObj.put("entityId", fEntity.getId());
                    fObj.put("entityCode", fEntity.getEntityCode());
                    fObj.put("entityName", fEntity.getEntityName());
                    fArray.put(fObj);
                    entityIdSet.add(id);
                }
                alignment.setEntityBlend(fArray.toString());
                alignment.setStatusFlag("1");
                alignmentMapper.insert(alignment);
            }
        }
    }

    /**
     * 实体属性添加向量库
     */
    public JSONObject entityPropToVector(DigitalTwinEntity entity, DigitalTwin digitalTwin, TableData tableData){
        //设置上级组织与新建实体的包含关系
        LocalStoreInfo newStoreInfo = LocalStoreInfo.builder()
                .abilityCode(entity.getAbilityCode())
                .twinCode(entity.getTwinCode())
                .entityCode(entity.getEntityCode())
                .entityDataId(entity.getEntityCode())
                .build();
        JSONObject map = new JSONObject();
        map.put("entityName", entity.getEntityName());
        JSONArray array = new JSONArray();
        map.put("propertyList", array);
        try (DigitalEntityReserver ignored = new DigitalEntityReserver(newStoreInfo)) {
            for(Map.Entry<String, DigitalTwinProperty> entry : digitalTwin.getProperties().entrySet()){
                String propertyCode = entry.getKey();
                if(isInnerProperty(propertyCode)){
                    continue;
                }
                DataSet dataSet = digitalTwin.getAspectValues(propertyCode, null);
                if(dataSet.isEmpty()){
                    log.error("当前孪生体 = {},没有此属性 = {}", entity.getTwinCode(), propertyCode);
                    return null;
                }
                JSONObject property = new JSONObject();
                JSONObject attributes = new JSONObject();
                KVCollection kv = dataSet.getFirstRow();
                List<FieldDefinition> list = dataSet.getSchema().getFields();
                for (FieldDefinition fieldDefinition : list) {
                    Object value = kv.getValue(fieldDefinition.getCode());
                    if(value != null){
                        attributes.put(fieldDefinition.getCode(), value);
                    }
                }
                property.put("attributes", attributes);
                property.put("propertyCode", entry.getValue().getPropertyDefinition().getName());
                array.put( property);
            }
            if(tableData != null){
                Map<String, Object> queryConditions = new HashMap<>();
                queryConditions.put("entityId", entity.getId());
                queryConditions.put("entityCode", entity.getEntityCode());
                Object result = searchService.preciseSearch(queryConditions, vectorTableName, 0,1);
                JSONObject object = new JSONObject( result);
                if(object.has("hits")){
                    object = object.getJSONObject("hits");
                    if(object.getInt("total") == 0){
                        String entityAttributes = map.toString();
                        tableData.addColumnValue("attributes", entityAttributes, false);
                        tableData.addColumnValue("entityAttributesVector", entityAttributes, true);
                        searchService.insert(tableData);
                    }
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return map;
    }

    /**
     * 添加列值
     */
    public void addColumnValue(TableData tableData, DigitalTwinEntity entity){
        tableData.addColumnValue("abilityCode", entity.getAbilityCode(), false);
        tableData.addColumnValue("entityId", entity.getId(), false);
        tableData.addColumnValue("entityCode", entity.getEntityCode(), false);
        tableData.addColumnValue("entityName", entity.getEntityName(), false);
        tableData.addColumnValue("twinId", entity.getTwinId(), false);
        tableData.addColumnValue("twinCode", entity.getTwinCode(), false);
        tableData.addColumnValue("twinName", entity.getTwinName(), false);
        tableData.addColumnValue("organizationId", entity.getOrganizationId(), false);
        tableData.addColumnValue("organizationCode", entity.getOrganizationCode(), false);
    }

    /**
     * 创建向量表
     */
    public void createVectorizerTable(){
        String sql = "SHOW TABLES LIKE '"+vectorTableName+"'";
        Object result = searchService.exeSql(sql, true);
        if(result == null){
            return;
        }
        cn.hutool.json.JSONArray array =  JSONUtil.parseArray(result);
        cn.hutool.json.JSONObject object = array.getJSONObject(0);
        if(object.getInt("total") > 0){
            array = object.getJSONArray("data");
            for(int i = 0; i < array.size(); i++){
                cn.hutool.json.JSONObject item = array.getJSONObject(i);
                // 判断表是否存在
                if(vectorTableName.equals(item.getStr("Table"))){
                    return;
                }
            }
        }
        List<ColumnDefinition> columns = new ArrayList<>();
        for(String fieldName : vectorFieldName){
            ColumnDefinition column = new ColumnDefinition();
            column.setTableName(vectorTableName);
            String[] fieldNameArr = fieldName.split("-");
            if(fieldNameArr.length == 1){
                column.setColumnName(fieldName);
                column.setColumnType("string");
            }else{
                column.setColumnName(fieldNameArr[0]);
                column.setColumnType(fieldNameArr[1]);
                column.setIsVector(true);
            }
            columns.add(column);
        }
        searchService.create(columns);
    }

    /**
     * 筛选命中
     */
    public static List<JSONObject> filterByKnnDistance(Object o){
        // 1. 提取所有命中项和它们的 knnDist
        List<org.json.JSONObject> allHits = new ArrayList<>();
        List<Double> distances = new ArrayList<>();
        org.json.JSONObject object = new org.json.JSONObject( o);
        if(object.has("hits")){
            object = object.getJSONObject("hits");
            org.json.JSONArray hits = object.getJSONArray("hits");
            for (int i = 0; i < hits.length(); i++) {
                org.json.JSONObject hit = hits.getJSONObject(i);
                allHits.add(hit);
                Double knnDist = hit.getDouble("knnDist");
                if(knnDist != null){
                    distances.add(knnDist);
                }
            }
        }

        final double SECOND_MAX_DIST = 0.5;

        List<Double> workingDistances = distances;

        if (distances.size() >= 2 && distances.get(0) < 0.1) {
            double secondDist = distances.get(1);
            if (secondDist <= SECOND_MAX_DIST) {
                workingDistances = distances.subList(1, distances.size()); // 从第二个开始
            }
        }

        // 计算相邻距离的间隔 (gap)
        List<Double> gaps = new ArrayList<>();
        for (int i = 1; i < workingDistances.size(); i++) {
            double gap = workingDistances.get(i) - workingDistances.get(i - 1);
            gaps.add(gap);
        }
        // 计算所有相邻距离差值（gaps）的平均值
        double avgGap = gaps.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
        // 将平均间隔乘以2 设置显著间隔阈值
        double thresholdGap = avgGap * 1.5;

        int splitIndex = -1;
        for (int i = 0; i < gaps.size(); i++) {
            if (gaps.get(i) > thresholdGap) {
                splitIndex = i;
                break;
            }
        }

        // 如果没找到，使用最大间隔
        if (splitIndex == -1 && !gaps.isEmpty()) {
            double maxGap = Collections.max(gaps);
            splitIndex = gaps.indexOf(maxGap);
        }

        // 使用 splitIndex 位置的值作为阈值
        double dynamicThreshold = distances.get(distances.size() - 1);
        if (splitIndex >= 0) {
            dynamicThreshold = distances.get(splitIndex == 0 ? 0 : splitIndex - 1); // 不是 get(splitIndex + 1)
        }

        // 最终阈值：取动态阈值和硬性上限的最小值
        double finalThreshold = Math.min(dynamicThreshold, 0.6);

        List<org.json.JSONObject> filteredHits = new ArrayList<>();
        for (int i = 0; i < allHits.size(); i++) {
            org.json.JSONObject hit = allHits.get(i);
            Double dist = distances.get(i);

            if (dist != null && dist <= finalThreshold) {
                filteredHits.add(hit);
            }
        }

        return filteredHits;
    }
}
