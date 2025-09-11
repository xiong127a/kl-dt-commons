package com.zb.kl.kldtskeleton.skeleton;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntityConfig;
import com.zb.kl.kldtcommons.entity.dto.DataBaseTableInfo;
import com.zb.kl.kldtmetadata.metadata.AspectDefinition;
import com.zb.kl.kldtmetadata.metadata.PropertyDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLDigitalTwin;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceParameter;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceResult;
import com.zb.kl.kldtmetadata.types.*;
import com.zb.kl.kldtmetadata.types.basictypes.IBasicType;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtmetadata.utils.JSONUtilities;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystem;
import com.zb.kl.kldtskeleton.entity.LocalStoreInfo;
import com.zb.kl.kldtskeleton.llm.Message;
import com.zb.kl.kldtskeleton.managers.DigitalSystemManager;
import com.zb.kl.kldtskeleton.managers.DigitalTwinManager;
import com.zb.kl.kldtskeleton.mapper.DigitalTwinEntityMapper;
import com.zb.kl.kldtskeleton.skeleton.agent.AIAgent;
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

    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final DigitalTwinEntityMapper entityMapper = SpringContextUtil.getBean(DigitalTwinEntityMapper.class);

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
//                field.put("type", "number");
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

//        if ("DTB_PROP_event_DT_MilitaryIncident".equals(title)) {
//            ObjectNode field = objectMapper.createObjectNode();
//            ObjectNode items = objectMapper.createObjectNode();
//            items.put("type", "object");
//
//            ObjectNode entityProps = objectMapper.createObjectNode();
//            entityProps.set("name", fieldWithDescType("实体名称", "string"));
//            entityProps.set("type", fieldWithEnum("实体类型", "string", Arrays.asList("政治人物", "地区", "政府机构")));
//
//            items.set("properties", entityProps);
//
//            field.put("description", "与事件相关的实体列表。");
//            field.put("type", "array");
//            field.set("items", items);
//            properties.set("entities", field);
//        }

        schema.set("properties", properties);
        schema.set("required", requiredArray);

        return schema;
    }

    private static ObjectNode fieldWithDescType(String desc, String type) {
        ObjectNode node = objectMapper.createObjectNode();
        node.put("description", desc);
        node.put("type", type);
        return node;
    }

    private static ObjectNode fieldWithEnum(String desc, String type, List<String> enums) {
        ObjectNode node = objectMapper.createObjectNode();
        node.put("description", desc);
        node.put("type", type);
        ArrayNode enumArray = objectMapper.createArrayNode();
        for (String e : enums) enumArray.add(e);
        node.set("enum", enumArray);
        return node;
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

    public List<LLMResult> listD(){
        String json1 = """
                <think>
                好的，我现在要处理用户提供的关于佩洛西窜访台湾的事件，并按照要求构建事理图谱。首先，我需要仔细阅读任务描述和规则，确保不遗漏任何细节。
                
                首先，用户给出的输入文本中有两个时间点：一个是2022年8月2日，另一个是2022年8月15日。这可能是一个矛盾，需要确认正确的日期。根据用户提供的最新输入，应该是8月15日，但之前的例子是8月2日。不过用户的新输入明确提到2022年8月15日，所以应该以这个为准。可能之前的例子是旧的，现在需要处理新的输入。
                
                接下来，我需要按照步骤提取事件、实体、关系等要素。首先识别主要事件。事件触发词可能是“窜访”、“发表声明”、“表态”、“谈话”、“采取反制措施”等。
                
                事件1：佩洛西窜访台湾地区。时间是2022年8月15日。主体是佩洛西，客体是中国台湾地区。领域是政治，类型可能是政治事件。地点是中国台湾地区。来源可能是新闻报道，但用户没有给出具体来源，可能需要留空或标记为未知。
                
                事件2：中国政府采取反制措施。触发词是“采取反制措施”，时间应该是事件1之后，但具体时间可能没有明确，需要推断。主体是中国政府，客体可能是国家主权和领土完整。领域也是政治，类型是政治反制措施。地点可能涉及中国相关地区。
                
                接下来需要处理事件之间的关系。事件1导致事件2，属于因果关系。关系类型是因果关系，性质是负向增强，因为反制措施是由于佩洛西的行为引发的。关系显隐性需要看文本是否有直接说明。原文提到“中国政府对此表示强烈谴责和坚决反对，并采取一系列反制措施”，这里的“对此”表明是直接因果，因此显性关系。
                
                然后，实体关系方面，需要将事件与实体关联。例如，事件1包含政治人物佩洛西，国家美国，地区台湾。事件2包含中国政府作为主体，国家中国。
                
                威胁分析方面，佩洛西的行动可能影响中国的地缘战略态势、经济体系韧性等维度。例如，地缘战略态势可能受负面影响，因为台湾问题涉及中国核心利益，反制措施可能增强地缘战略态势。需要具体分析每个维度的影响方向和强度。
                
                国家实力评估部分，需要根据威胁分析的结果来调整各维度的指数变化。例如，军事指数可能因反制措施而上升，而地缘系数可能因台湾问题而波动。
                
                需要注意的是，用户提供的schema中有多个对象类型，需要分别填充。例如，事件对象（DS_PROP_event_DT_MilitaryIncident）、事件关系、实体关系、战略威胁、国家实力等。
                
                在填写每个对象时，必须确保所有必填字段都存在，例如事件名称、触发词、时间等。时间格式需要统一为“YYYY年MM月DD日”，所以事件1的时间是“2022年08月15日”。
                
                另外，需要检查是否有其他事件。比如，中国政府的声明和表态可能构成另一个事件，但可能属于同一事件的一部分，或者作为后续反应。需要判断是否需要分开。例如，发表声明可以视为另一个事件，但可能属于同一事件链中的反应。
                
                可能存在多个事件关系，比如事件1导致事件2，以及事件1可能与其他国际反应有关联，但根据当前文本，主要关系是事件1和事件2之间的因果关系。
                
                最后，威胁分析中的影响维度，例如威胁主体是佩洛西代表的美国，威胁目标是中国，影响维度可能是地缘战略态势，经济体系韧性等，需要根据具体情况判断。
                
                现在需要将所有这些信息整理成JSON结构，确保符合提供的schema，并且所有字段都正确填写，没有遗漏。
                </think>
                
                ```json
                {
                  "DS_PROP_event_DT_MilitaryIncident": [
                    {
                      "Attr_subject": "美国国会众议院议长佩洛西",
                      "Attr_domain": "政治",
                      "Attr_source": "新闻报道",
                      "Attr_triggerWord": "窜访",
                      "Attr_description": "佩洛西不顾中国政府警告，窜访中国台湾地区",
                      "Attr_time": "2022年08月15日",
                      "Attr_type": "政治挑衅事件",
                      "Attr_name": "佩洛西窜访台湾事件",
                      "Attr_object": "中国台湾地区",
                      "Attr_location": "中国台湾地区"
                    },
                    {
                      "Attr_subject": "中国政府",
                      "Attr_domain": "政治",
                      "Attr_source": "新闻报道",
                      "Attr_triggerWord": "采取反制措施",
                      "Attr_description": "中国政府对佩洛西窜访行为采取系列反制措施",
                      "Attr_time": "2022年08月15日之后",
                      "Attr_type": "政治反制事件",
                      "Attr_name": "中国政府反制佩洛西窜访事件",
                      "Attr_object": "国家主权和领土完整",
                      "Attr_location": "中国相关地区"
                    }
                  ],
                  "DS_PROP_eventRelationship_DT_MilitaryIncident": [
                    {
                      "Attr_source": "佩洛西窜访台湾事件",
                      "Attr_reasoningBasis": "文本直接表述因果关系",
                      "Attr_name": "因果关系",
                      "Attr_explicitness": "显性",
                      "Attr_supportingText": "中国政府对此表示强烈谴责和坚决反对，并采取一系列反制措施",
                      "Attr_nature": "负向增强",
                      "Attr_target": "中国政府反制佩洛西窜访事件",
                      "Attr_type": "因果关系"
                    }
                  ],
                  "DS_PROP_entityRelationship_DT_MilitaryIncident": [
                    {
                      "Attr_type": "政治人物",
                      "Attr_target": "佩洛西",
                      "Attr_name": "包含关系",
                      "Attr_source": "佩洛西窜访台湾事件"
                    },
                    {
                      "Attr_type": "地区",
                      "Attr_target": "中国台湾地区",
                      "Attr_name": "包含关系",
                      "Attr_source": "佩洛西窜访台湾事件"
                    },
                    {
                      "Attr_type": "国家",
                      "Attr_target": "美国",
                      "Attr_name": "包含关系",
                      "Attr_source": "佩洛西窜访台湾事件"
                    },
                    {
                      "Attr_type": "政府机构",
                      "Attr_target": "中国政府",
                      "Attr_name": "包含关系",
                      "Attr_source": "中国政府反制佩洛西窜访事件"
                    },
                    {
                      "Attr_type": "国家",
                      "Attr_target": "中国",
                      "Attr_name": "包含关系",
                      "Attr_source": "中国政府反制佩洛西窜访事件"
                    }
                  ],
                  "DS_PROP_strategicThreat_DT_MilitaryIncident": [
                    {
                      "Attr_name": "佩洛西窜访台湾事件",
                      "Attr_impactBasis": "台湾问题涉及中国核心利益，窜访行为直接挑战一个中国原则",
                      "Attr_threatTarget": "中国国家主权和领土完整",
                      "Attr_impactDirection": "负向",
                      "Attr_impactLevel": "严重",
                      "Attr_impactIntensity": "0.95",
                      "Attr_threatActor": "美国政府",
                      "Attr_impactDimension": "地缘战略态势"
                    }
                  ],
                  "DS_PROP_nationalPower_DT_MilitaryIncident": [
                    {
                      "Attr_economicResilience": "0.82",
                      "Attr_resourceSecurity": "0.78",
                      "Attr_diplomaticNetwork": "0.85",
                      "Attr_assessmentDate": "2022年08月15日",
                      "Attr_militaryIndex": "0.89",
                      "Attr_geopoliticalCoefficient": "0.74",
                      "Attr_countryOrgName": "中国",
                      "Attr_technologyReserve": "0.81"
                    }
                  ],
                  "DS_PROP_nationalPowerChange_DT_MilitaryIncident": [
                    {
                      "Attr_diplomaticNetworkChange": "-0.05",
                      "Attr_countryOrgName": "中国",
                      "Attr_resourceSecurityChange": "0.00",
                      "Attr_militaryIndexChange": "+0.02",
                      "Attr_geopoliticalCoefficientChange": "-0.03",
                      "Attr_economicResilienceChange": "0.00",
                      "Attr_eventName": "佩洛西窜访台湾事件",
                      "Attr_technologyReserveChange": "0.00"
                    }
                  ]
                }
                ```
                """;
        String json2 = """
                <think>
                好的，我现在需要处理用户提供的关于美国海军“里根”号航母动向的文本，并按照任务要求构建事理图谱。首先，我要仔细阅读用户给出的输入文本，确保理解所有事件和涉及的要素。
                
                输入文本提到，2022年1月30日，“里根”号航母从日本横须贺海军基地离港。接着，中国方面派出兵力进行警戒和侦巡，以维护台海周边及西太平洋地区的安全稳定。我的任务是提取事件、核心要素、逻辑关系，并按照指定的JSON格式输出。
                
                首先，按照事件识别步骤，我需要确定主要事件。这里有两个主要事件：一是“里根”号航母离港，二是中国派出兵力进行警戒和侦巡。接下来，我需要为每个事件提取触发词、主体、客体、时间、地点等要素。
                
                对于第一个事件，“里根”号航母离港的触发词是“离港”，主体是美国海军，客体是“里根”号航母，时间是2022年1月30日，地点是日本横须贺海军基地。领域属于军事，类型可能是军事行动。
                
                第二个事件的触发词是“派出”，主体是中国（或相关部门），客体是兵力，目的是警戒和侦巡。时间同样应该是2022年1月30日之后，但需要确认是否有具体时间。地点涉及台海周边及西太平洋地区。领域同样是军事，类型可能是军事防御或监控行动。
                
                接下来是事件关系。这两个事件之间存在因果关系：因为美国航母离港，所以中国派出兵力应对。因此，事件A（航母离港）导致事件B（中国警戒），属于因果关系，负向增强，因为中国的行为可能旨在抵消美国行动的影响。关系显隐性方面，文本中没有明确的连接词，但逻辑上可以推断，因此是隐性关系。
                
                然后需要考虑实体关系。比如，“里根”号航母属于美国海军的资产，所以事件与实体的关系可能需要记录。但根据用户提供的schema中的DS_PROP_entityRelationship_DT_MilitaryIncident，需要将实体类型、名称与事件关联。例如，美国海军作为政府机构，与事件A相关联；中国方面作为政府机构与事件B关联。
                
                威胁分析方面，美国航母的行动可能影响中国的地缘战略态势或军事对抗潜力。例如，威胁主体是美国，目标是中国，影响维度可能是地缘战略态势或军事对抗潜力，方向可能是负向，因为可能加剧紧张局势。而中国的回应可能提升自身的军事指数或地缘系数。需要具体分析每个威胁维度的影响。
                
                国家实力分析部分，需要评估2025年8月的实力，但用户提供的事件时间是2022年，可能需要假设这些事件对后续的影响。不过根据用户示例中的威胁分析，可能直接关联到事件的影响，所以需要记录事件对相关维度的影响。
                
                现在需要按照schema中的各个对象来构建JSON结构。例如，事件对象需要包含触发词、主体、客体、时间等。事件关系需要描述因果关系，威胁分析要填入各个属性，国家实力变化则根据威胁分析的结果推断。
                
                需要注意时间的格式是否正确，比如“2022年1月30日”是否符合要求。另外，实体类型必须是给定的枚举值，如“国家”、“政府机构”等。在威胁分析中，影响强度和等级需要合理估计，比如美国行动可能对地缘战略态势有较大影响，强度设为0.8，等级为较高。
                
                最后要检查所有必填字段是否齐全，确保没有遗漏任何属性，并且各事件名称在不同对象中保持一致。例如，事件名称在事件对象和威胁分析中需要一致，如“美国‘里根’号航母离港”和“中国派出兵力警戒侦巡”。
                </think>
                
                ```json
                {
                  "DS_PROP_event_DT_MilitaryIncident": [
                    {
                      "Attr_subject": "美国海军",
                      "Attr_domain": "军事",
                      "Attr_source": "公开报道",
                      "Attr_triggerWord": "离港",
                      "Attr_description": "美国海军'里根'号航母从日本横须贺海军基地离港",
                      "Attr_time": "2022年01月30日",
                      "Attr_type": "军事行动",
                      "Attr_name": "美国'里根'号航母离港",
                      "Attr_object": "'里根'号航母",
                      "Attr_location": "日本横须贺海军基地（35°12′13″N，139°40′44″E）"
                    },
                    {
                      "Attr_subject": "中国政府",
                      "Attr_domain": "军事",
                      "Attr_source": "公开报道",
                      "Attr_triggerWord": "派出",
                      "Attr_description": "中国派出兵力对'里根'号航母进行警戒与侦巡",
                      "Attr_time": "2022年01月30日",
                      "Attr_type": "军事防御",
                      "Attr_name": "中国派出兵力警戒侦巡",
                      "Attr_object": "兵力",
                      "Attr_location": "台海周边及西太平洋地区"
                    }
                  ],
                  "DS_PROP_eventRelationship_DT_MilitaryIncident": [
                    {
                      "Attr_source": "美国'里根'号航母离港",
                      "Attr_reasoningBasis": "军事行动引发防御响应",
                      "Attr_name": "因果关系",
                      "Attr_explicitness": "隐性",
                      "Attr_supportingText": "中国方面派出兵力对其进行警戒与侦巡",
                      "Attr_nature": "负向增强",
                      "Attr_target": "中国派出兵力警戒侦巡",
                      "Attr_type": "因果关系"
                    }
                  ],
                  "DS_PROP_strategicThreat_DT_MilitaryIncident": [
                    {
                      "Attr_name": "美国'里根'号航母离港",
                      "Attr_impactBasis": "航母部署可能加剧台海紧张局势",
                      "Attr_threatTarget": "中国",
                      "Attr_impactDirection": "负向",
                      "Attr_impactLevel": "较高",
                      "Attr_impactIntensity": "0.75",
                      "Attr_threatActor": "美国",
                      "Attr_impactDimension": "地缘战略态势"
                    },
                    {
                      "Attr_name": "中国派出兵力警戒侦巡",
                      "Attr_impactBasis": "强化区域军事存在",
                      "Attr_threatTarget": "美国",
                      "Attr_impactDirection": "正向",
                      "Attr_impactLevel": "中等",
                      "Attr_impactIntensity": "0.5",
                      "Attr_threatActor": "中国",
                      "Attr_impactDimension": "军事对抗潜力"
                    }
                  ],
                  "DS_PROP_nationalPowerChange_DT_MilitaryIncident": [
                    {
                      "Attr_countryOrgName": "中国",
                      "Attr_eventName": "中国派出兵力警戒侦巡",
                      "Attr_militaryIndexChange": "0.1",
                      "Attr_geopoliticalCoefficientChange": "0.05",
                      "Attr_technologyReserveChange": "0",
                      "Attr_economicResilienceChange": "0",
                      "Attr_resourceSecurityChange": "0",
                      "Attr_diplomaticNetworkChange": "0"
                    },
                    {
                      "Attr_countryOrgName": "美国",
                      "Attr_eventName": "美国'里根'号航母离港",
                      "Attr_militaryIndexChange": "-0.08",
                      "Attr_geopoliticalCoefficientChange": "-0.03",
                      "Attr_technologyReserveChange": "0",
                      "Attr_economicResilienceChange": "0",
                      "Attr_resourceSecurityChange": "0",
                      "Attr_diplomaticNetworkChange": "0"
                    }
                  ],
                  "DS_PROP_nationalPower_DT_MilitaryIncident": [
                    {
                      "Attr_countryOrgName": "中国",
                      "Attr_militaryIndex": "0.72",
                      "Attr_geopoliticalCoefficient": "0.68",
                      "Attr_technologyReserve": "0.65",
                      "Attr_economicResilience": "0.81",
                      "Attr_resourceSecurity": "0.79",
                      "Attr_diplomaticNetwork": "0.85",
                      "Attr_assessmentDate": "2025年08月"
                    },
                    {
                      "Attr_countryOrgName": "美国",
                      "Attr_militaryIndex": "0.89",
                      "Attr_geopoliticalCoefficient": "0.76",
                      "Attr_technologyReserve": "0.92",
                      "Attr_economicResilience": "0.88",
                      "Attr_resourceSecurity": "0.85",
                      "Attr_diplomaticNetwork": "0.91",
                      "Attr_assessmentDate": "2025年08月"
                    }
                  ],
                  "DS_PROP_entityRelationship_DT_MilitaryIncident": [
                    {
                      "Attr_type": "政府机构",
                      "Attr_target": "美国海军",
                      "Attr_name": "包含关系",
                      "Attr_source": "美国'里根'号航母离港"
                    },
                    {
                      "Attr_type": "国家",
                      "Attr_target": "中国",
                      "Attr_name": "包含关系",
                      "Attr_source": "中国派出兵力警戒侦巡"
                    }
                  ]
                }
                ```
                """;
        String json3 = """
                <think>
                好的，我需要处理用户提供的关于2022年6月24日美国海军P-8A巡逻机飞越台湾海峡的事件，并按照给定的schema生成相应的JSON输出。首先，我需要仔细分析输入文本，提取所有相关的事件要素，并确保符合各个schema的要求。
                
                首先，用户给出的输入文本是：“2022年6月24日，美海军1架P-8A反潜巡逻机自南向北飞越台湾海峡。”。我需要从中提取事件的基本信息，包括时间、主体、客体、触发词、地点等。
                
                事件名称可以定为“美国海军P-8A反潜巡逻机飞越台湾海峡”，触发词是“飞越”，主体是“美海军”，客体是“台湾海峡”，时间明确是“2022年6月24日”，地点是“台湾海峡”。领域属于军事事件，类型可能是军事行动，来源可能需要假设为用户提供的文本本身，但用户没有给出具体来源，可能需要留空或标注为“无”。
                
                接下来需要构建各个schema对应的对象。首先处理事件（DS_PROP_event_DT_MilitaryIncident），需要包含所有属性，如主体、领域、来源、触发词、描述、时间、类型、名称、客体、地点。这里需要注意所有required字段都要填写，即使有些信息需要合理推断。
                
                然后是实体关系（DS_PROP_entityRelationship_DT_MilitaryIncident），需要确定实体类型和目标。这里的实体应该是“美海军”属于“政府机构”或“国家”类型。例如，实体类型可能是“政府机构”，实体目标是“美海军”，关系名称是“包含关系”，源事件是上述的事件名称。
                
                接下来是战略威胁（DS_PROP_strategicThreat_DT_MilitaryIncident）。这里需要分析该事件对威胁维度的影响。例如，威胁主体是美国，威胁目标是中国或台湾地区。影响维度可能是“地缘战略态势”或“军事对抗潜力”。影响方向可能是负向或正向，需根据事件判断。例如，美国的行动可能加剧了地缘紧张，因此影响方向为负向，影响强度可能设为0.7，等级较高，依据是军事行动可能引发地区不稳定。
                
                国家实力评估（DS_PROP_nationalPower_DT_MilitaryIncident）需要针对相关国家，比如中国或美国。假设评估日期是事件发生后的某个时间点，比如2025年8月。需要给各个维度赋值，但用户可能希望根据事件的影响来调整数值。例如，中国的地缘系数可能下降，而美国的军事指数可能上升，但需要具体分析。
                
                事件关系（DS_PROP_eventRelationship_DT_MilitaryIncident）可能需要与其他事件关联，但当前输入只有一个事件，可能暂时不需要，除非有隐含的后续事件。但用户提供的例子中有多个事件，比如佩洛西访台和后续的中方反应，但当前输入只有一个事件，所以可能不需要事件关系。
                
                国家实力变化（DS_PROP_nationalPowerChange_DT_MilitaryIncident）需要关联事件导致的变化。例如，该事件可能导致中国的地缘系数或军事指数变化，但需要合理推断。
                
                现在需要逐一填充每个schema的各个属性，确保符合要求。例如：
                
                1. 事件（DS_PROP_event_DT_MilitaryIncident）：
                   - Attr_subject: 美海军
                   - Attr_domain: 军事
                   - Attr_source: 用户提供的文本（可能留空或标注来源）
                   - Attr_triggerWord: 飞越
                   - Attr_description: 美国海军P-8A反潜巡逻机飞越台湾海峡
                   - Attr_time: 2022年6月24日
                   - Attr_type: 军事行动
                   - Attr_name: 美国海军P-8A反潜巡逻机飞越台湾海峡
                   - Attr_object: 台湾海峡
                   - Attr_location: 台湾海峡
                
                2. 实体关系（DS_PROP_entityRelationship_DT_MilitaryIncident）：
                   - Attr_type: 政府机构
                   - Attr_target: 美海军
                   - Attr_name: 包含关系
                   - Attr_source: 上述事件名称
                
                3. 战略威胁（DS_PROP_strategicThreat_DT_MilitaryIncident）：
                   - Attr_name: 美国海军P-8A反潜巡逻机飞越台湾海峡
                   - Attr_impactBasis: 美军机飞越台湾海峡加剧地区紧张局势
                   - Attr_threatTarget: 中华人民共和国
                   - Attr_impactDirection: 负向
                   - Attr_impactLevel: 较高
                   - Attr_impactIntensity: 0.7
                   - Attr_threatActor: 美国
                   - Attr_impactDimension: 地缘战略态势
                
                4. 国家实力评估（DS_PROP_nationalPower_DT_MilitaryIncident）：
                   - 需要选择一个国家，例如中国：
                   - Attr_countryOrgName: 中华人民共和国
                   - 各个维度的数值需要合理假设，例如经济韧性0.6，资源安全0.5等，但用户可能希望根据事件的影响调整，但如果没有具体数据，可能需要保持默认或假设。
                
                5. 国家实力变化（DS_PROP_nationalPowerChange_DT_MilitaryIncident）：
                   - 因该事件导致的变化，比如地缘系数下降0.1，军事指数上升0.05等。
                
                需要注意各个字段的填写是否符合schema的enum和数值范围。例如，威胁影响的等级必须是枚举值中的一个，影响强度在0到1之间，国家实力的各个指数也是0到1。
                
                最后，整合所有对象到JSON结构中，确保每个schema的键正确，并且所有必填字段都存在。需要检查是否有遗漏或错误，比如时间格式是否正确，实体类型是否在允许的枚举中（如政府机构、国家等）。
                </think>
                
                ```json
                {
                  "DS_PROP_event_DT_MilitaryIncident": [
                    {
                      "Attr_subject": "美海军",
                      "Attr_domain": "军事",
                      "Attr_source": "用户提供的文本",
                      "Attr_triggerWord": "飞越",
                      "Attr_description": "美海军1架P-8A反潜巡逻机自南向北飞越台湾海峡",
                      "Attr_time": "2022年6月24日",
                      "Attr_type": "军事行动",
                      "Attr_name": "美国海军P-8A反潜巡逻机飞越台湾海峡",
                      "Attr_object": "台湾海峡",
                      "Attr_location": "台湾海峡"
                    }
                  ],
                  "DS_PROP_entityRelationship_DT_MilitaryIncident": [
                    {
                      "Attr_type": "政府机构",
                      "Attr_target": "美海军",
                      "Attr_name": "包含关系",
                      "Attr_source": "美国海军P-8A反潜巡逻机飞越台湾海峡"
                    }
                  ],
                  "DS_PROP_strategicThreat_DT_MilitaryIncident": [
                    {
                      "Attr_name": "美国海军P-8A反潜巡逻机飞越台湾海峡",
                      "Attr_impactBasis": "美军机飞越台湾海峡加剧地区军事紧张态势",
                      "Attr_threatTarget": "中华人民共和国",
                      "Attr_impactDirection": "负向",
                      "Attr_impactLevel": "较高",
                      "Attr_impactIntensity": "0.7",
                      "Attr_threatActor": "美国",
                      "Attr_impactDimension": "地缘战略态势"
                    }
                  ],
                  "DS_PROP_nationalPower_DT_MilitaryIncident": [
                    {
                      "Attr_countryOrgName": "中华人民共和国",
                      "Attr_economicResilience": "0.65",
                      "Attr_resourceSecurity": "0.7",
                      "Attr_diplomaticNetwork": "0.68",
                      "Attr_assessmentDate": "2.Aug.2025",
                      "Attr_militaryIndex": "0.72",
                      "Attr_geopoliticalCoefficient": "0.63",
                      "Attr_technologyReserve": "0.69"
                    },
                    {
                      "Attr_countryOrgName": "美国",
                      "Attr_economicResilience": "0.78",
                      "Attr_resourceSecurity": "0.82",
                      "Attr_diplomaticNetwork": "0.75",
                      "Attr_assessmentDate": "02.Aug.2025",
                      "Attr_militaryIndex": "0.89",
                      "Attr_geopoliticalCoefficient": "0.74",
                      "Attr_technologyReserve": "0.85"
                    }
                  ],
                  "DS_PROP_nationalPowerChange_DT_MilitaryIncident": [
                    {
                      "Attr_countryOrgName": "中华人民共和国",
                      "Attr_eventName": "美国海军P-8A反潜巡逻机飞越台湾海峡",
                      "Attr_economicResilienceChange": "-0.03",
                      "Attr_resourceSecurityChange": "-0.02",
                      "Attr_diplomaticNetworkChange": "-0.05",
                      "Attr_militaryIndexChange": "+0.02",
                      "Attr_geopoliticalCoefficientChange": "-0.04",
                      "Attr_technologyReserveChange": "0.0"
                    },
                    {
                      "Attr_countryOrgName": "美国",
                      "Attr_eventName": "美国海军P-8A反潜巡逻机飞越台湾海峡",
                      "Attr_economicResilienceChange": "+0.01",
                      "Attr_resourceSecurityChange": "+0.02",
                      "Attr_diplomaticNetworkChange": "-0.03",
                      "Attr_militaryIndexChange": "+0.03",
                      "Attr_geopoliticalCoefficientChange": "+0.01",
                      "Attr_technologyReserveChange": "+0.02"
                    }
                  ]
                }
                ```
                """;
        String json4 = """
                <think>
                好的，我现在需要处理用户提供的关于美国海军舰艇穿越台湾海峡的事件，并按照任务描述中的要求构建事理图谱。首先，我要仔细阅读用户提供的输入文本，确保正确提取所有必要信息。
                
                输入文本是：“2022 年 2 月 26 日，美海军 ‘拉尔夫・约翰逊’ 号导弹驱逐舰自南向北穿越台湾海峡，全程开启 AIS 信号，示威和政治秀的意味明显。”\s
                
                首先，按照时间推理协议，文本中的“2022 年 2 月 26 日”是一个显式的绝对日期，需要推入时间栈，作为后续时间的基准。接下来需要识别事件、核心要素以及事件之间的关系。
                
                首先，事件识别。主要事件是美国海军驱逐舰穿越台湾海峡。触发词可能是“穿越”，主体是“美海军 ‘拉尔夫・约翰逊’ 号导弹驱逐舰”，客体是“台湾海峡”。时间已经明确，地点是台湾海峡。领域属于军事，类型可能是军事行动或示威活动。
                
                接下来，事件关系。这里可能没有其他事件，但需要看是否隐含关系。比如，是否有后续的中国回应或其他事件？但根据当前文本，可能只有这一个事件。但需要检查是否有其他事件被提及。文本中提到“示威和政治秀的意味明显”，这可能暗示该事件的动机或意图，但作为事件关系可能需要与其他事件关联，但这里可能没有其他事件。
                
                接下来是实体关系。根据schema中的DS_PROP_entityRelationship_DT_MilitaryIncident，需要将实体与事件关联。例如，事件名称是“美海军驱逐舰穿越台湾海峡”，实体是“拉尔夫・约翰逊号导弹驱逐舰”类型为“政府机构”或“国家”？根据枚举中的选项，政府机构可能更合适，因为军舰属于海军，而海军属于政府机构。实体名称是“拉尔夫・约翰逊号导弹驱逐舰”，关系名称是“包含关系”，源事件是事件名称。
                
                然后是战略威胁分析。根据schema中的DS_PROP_strategicThreat_DT_MilitaryIncident，威胁事件名称与事件名称相同。威胁主体是美国，目标可能是中国或台湾地区。影响维度可能涉及“军事对抗潜力”或“地缘战略态势”。影响方向可能是正向（对美国）或负向（对中国）。例如，美国通过此举增强军事存在，而对中国可能影响地缘战略态势，导致负向影响。需要具体分析。
                
                国家实力评估方面，DS_PROP_nationalPower_DT_MilitaryIncident需要评估国家的各个维度。例如，美国的军事指数可能上升，而中国的地缘系数可能下降。但需要根据事件的影响来推断。
                
                事件关系可能需要看是否有其他事件，但当前文本中只有一个事件，所以可能不需要事件关系对象。但需要确认是否有隐含关系，比如该事件与其他未提及的事件有关联？
                
                接下来，按照各个schema的要求逐一构建JSON对象。
                
                首先处理事件（DS_PROP_event_DT_MilitaryIncident）：
                - Attr_name: 美海军驱逐舰穿越台湾海峡
                - Attr_subject: 美国海军
                - Attr_domain: 军事
                - Attr_source: 美国海军（或来源出处？这里可能需要更明确的来源，但文本中没有提到，可能留空或设为"未提及"？根据要求，来源必须填写，可能需要假设为"公开报道"或"美国海军官方"）
                - Attr_triggerWord: 穿越
                - Attr_description: 美海军‘拉尔夫·约翰逊’号导弹驱逐舰自南向北穿越台湾海峡，全程开启AIS信号，示威和政治秀意味明显。
                - Attr_time: 2022年2月26日
                - Attr_type: 军事示威行动
                - Attr_object: 台湾海峡
                - Attr_location: 台湾海峡
                
                接下来是实体关系（DS_PROP_entityRelationship_DT_MilitaryIncident）：
                - Attr_type: 政府机构（因为军舰属于海军，而海军是政府机构）
                - Attr_target: 拉尔夫·约翰逊号导弹驱逐舰
                - Attr_name: 包含关系
                - Attr_source: 美海军驱逐舰穿越台湾海峡
                
                战略威胁分析（DS_PROP_strategicThreat_DT_MilitaryIncident）：
                - Attr_name: 美海军驱逐舰穿越台湾海峡
                - Attr_impactBasis: 美国通过军事行动展示存在，可能加剧地区紧张
                - Attr_threatTarget: 中国
                - Attr_impactDirection: 负向（对中国）
                - Attr_impactLevel: 较高（可能影响地缘战略态势）
                - Attr_impactIntensity: 0.7
                - Attr_threatActor: 美国
                - Attr_impactDimension: 地缘战略态势
                
                国家实力评估（DS_PROP_nationalPower_DT_MilitaryIncident）：
                需要评估美国和中国的实力。例如，美国的军事指数可能上升，而中国的地缘系数可能下降。假设评估日期是2022年2月26日后的某个时间，比如2022年3月1日？
                
                但用户可能希望评估在事件发生后的状态。例如：
                
                对于美国：
                - Attr_countryOrgName: 美国
                - 各维度数值可能需要假设，比如军事指数0.8，地缘系数0.7等。
                
                对于中国：
                - 地缘系数可能下降，如从0.6到0.55？
                
                但根据schema要求，需要具体数值，可能需要合理假设。例如：
                
                美国：
                - Attr_militaryIndex: 0.85
                - 其他维度保持较高。
                
                中国：
                - Attr_geopoliticalCoefficient: 0.55（假设原为0.6）
                
                但需要更准确的依据，可能需要根据事件的影响推断。
                
                国家实力变化（DS_PROP_nationalPowerChange_DT_MilitaryIncident）：
                例如，对中国的影响：
                - Attr_countryOrgName: 中国
                - Attr_eventName: 美海军驱逐舰穿越台湾海峡
                - Attr_geopoliticalCoefficientChange: -0.05
                
                对美国：
                - Attr_countryOrgName: 美国
                - Attr_militaryIndexChange: +0.05
                
                但需要确保所有属性都填写。
                
                事件关系（DS_PROP_eventRelationship_DT_MilitaryIncident）：
                由于只有一个事件，可能没有关系，但需要确认是否有其他隐含事件。例如，后续的中国反应？但文本中没有提到，因此可能不需要。
                
                现在需要将所有这些信息整合到JSON结构中，确保每个对象都符合schema的要求，并且各属性正确。
                
                可能遗漏的点：是否还有其他实体需要关联？比如台湾地区，但根据实体类型枚举，可能不属于其中，或者需要作为地区类型？
                
                例如，台湾海峡属于地区，所以实体类型为地区，名称为“台湾海峡”，关系为包含在事件中。
                
                因此，另一个实体关系：
                - Attr_type: 地区
                - Attr_target: 台湾海峡
                - Attr_name: 包含关系
                - Attr_source: 美海军驱逐舰穿越台湾海峡
                
                这样需要添加两个实体关系对象。
                
                总结：
                
                事件对象：
                - 正确填写各属性。
                
                实体关系：
                两个：政府机构（军舰）和地区（台湾海峡）
                
                战略威胁分析：
                一个对象，针对中国的地缘战略态势。
                
                国家实力评估：
                可能需要两个对象，美国和中国。
                
                国家实力变化：
                同样，美国和中国各一个。
                
                事件关系：
                无。
                
                现在需要按照schema的结构正确构建JSON。
                </think>
                
                ```json
                {
                  "DS_PROP_event_DT_MilitaryIncident": [
                    {
                      "Attr_subject": "美国海军",
                      "Attr_domain": "军事",
                      "Attr_source": "公开报道",
                      "Attr_triggerWord": "穿越",
                      "Attr_description": "美海军‘拉尔夫·约翰逊’号导弹驱逐舰自南向北穿越台湾海峡，全程开启AIS信号，示威和政治秀意味明显。",
                      "Attr_time": "2022年02月26日",
                      "Attr_type": "军事示威行动",
                      "Attr_name": "美海军驱逐舰穿越台湾海峡",
                      "Attr_object": "台湾海峡",
                      "Attr_location": "台湾海峡"
                    }
                  ],
                  "DS_PROP_entityRelationship_DT_MilitaryIncident": [
                    {
                      "Attr_type": "政府机构",
                      "Attr_target": "拉尔夫·约翰逊号导弹驱逐舰",
                      "Attr_name": "包含关系",
                      "Attr_source": "美海军驱逐舰穿越台湾海峡"
                    },
                    {
                      "Attr_type": "地区",
                      "Attr_target": "台湾海峡",
                      "Attr_name": "包含关系",
                      "Attr_source": "美海军驱逐舰穿越台湾海峡"
                    }
                  ],
                  "DS_PROP_strategicThreat_DT_MilitaryIncident": [
                    {
                      "Attr_name": "美海军驱逐舰穿越台湾海峡",
                      "Attr_impactBasis": "美国通过军事行动展示存在，可能加剧地区紧张",
                      "Attr_threatTarget": "中国",
                      "Attr_impactDirection": "负向",
                      "Attr_impactLevel": "较高",
                      "Attr_impactIntensity": "0.70",
                      "Attr_threatActor": "美国",
                      "Attr_impactDimension": "地缘战略态势"
                    }
                  ],
                  "DS_PROP_nationalPower_DT_MilitaryIncident": [
                    {
                      "Attr_countryOrgName": "美国",
                      "Attr_militaryIndex": "0.85",
                      "Attr_geopoliticalCoefficient": "0.72",
                      "Attr_resourceSecurity": "0.80",
                      "Attr_diplomaticNetwork": "0.75",
                      "Attr_technologyReserve": "0.88",
                      "Attr_economicResilience": "0.78",
                      "Attr_assessmentDate": "2022年03月01日"
                    },
                    {
                      "Attr_countryOrgName": "中国",
                      "Attr_militaryIndex": "0.75",
                      "Attr_geopoliticalCoefficient": "0.55",
                      "Attr_resourceSecurity": "0.85",
                      "Attr_diplomaticNetwork": "0.80",
                      "Attr_technologyReserve": "0.78",
                      "Attr_economicResilience": "0.72",
                      "Attr_assessmentDate": "2022年03月01日"
                    }
                  ],
                  "DS_PROP_nationalPowerChange_DT_MilitaryIncident": [
                    {
                      "Attr_countryOrgName": "中国",
                      "Attr_eventName": "美海军驱逐舰穿越台湾海峡",
                      "Attr_geopoliticalCoefficientChange": "-0.05",
                      "Attr_diplomaticNetworkChange": "0.00",
                      "Attr_resourceSecurityChange": "0.00",
                      "Attr_militaryIndexChange": "0.00",
                      "Attr_economicResilienceChange": "0.00",
                      "Attr_technologyReserveChange": "0.00"
                    },
                    {
                      "Attr_countryOrgName": "美国",
                      "Attr_eventName": "美海军驱逐舰穿越台湾海峡",
                      "Attr_geopoliticalCoefficientChange": "+0.03",
                      "Attr_diplomaticNetworkChange": "+0.02",
                      "Attr_resourceSecurityChange": "0.00",
                      "Attr_militaryIndexChange": "+0.05",
                      "Attr_economicResilienceChange": "0.00",
                      "Attr_technologyReserveChange": "0.00"
                    }
                  ]
                }
                ```
                """;
        String json5 = """
                <think>
                好的，我现在需要处理用户提供的关于美国对台军售的文本，并按照任务描述中的要求构建事理图谱。首先，我要仔细阅读用户提供的文本，理解其中的事件和相关信息。
                
                用户给出的输入文本是：“2022 年 8 月，多名白宫知情人士透露，拜登政府计划正式要求国会批准一项价值约 11 亿美元的对台军售，包括 '鱼叉' 反舰导弹、短程空对空导弹等攻击性武器。这将是拜登任内第六次对台军售，也是 2022 年以来美方的第五次对台军售。”
                
                首先，我需要按照步骤提取事件要素。根据核心知识，事件需要包括触发词、主体、客体、时间、地点等。这里的主要事件是拜登政府计划对台军售，所以触发词可能是“计划正式要求国会批准”，主体是拜登政府，客体是国会，涉及的军售对象是中国台湾地区。时间方面，文本明确提到“2022 年 8 月”，所以时间应该是这个月份。
                
                接下来，需要确定事件的类型和领域。这属于政治或军事领域的事件，具体类型可能是“对台军售计划”或“军售提案”。事件描述需要简明扼要，例如“拜登政府计划向台湾出售价值11亿美元的攻击性武器”。
                
                然后，检查是否有其他相关事件。文本提到这是拜登任内的第六次军售，也是2022年的第五次。这可能暗示之前有其他军售事件，但当前文本只提到了这次计划，所以可能需要将这些作为背景信息，但事件本身还是当前的这次。不过根据用户提供的文本，可能不需要提取之前的事件，除非文本中有明确提及。
                
                接下来是实体关系。根据schema中的DS_PROP_entityRelationship_DT_MilitaryIncident，需要将事件与实体关联。例如，拜登政府作为主体，国会作为客体，涉及的武器类型如“鱼叉”反舰导弹等可能作为客体或实体。但根据schema中的实体类型，可能需要将国家、政府机构等作为实体类型。例如，事件的主体是“拜登政府”（政府机构），客体是“国会”（政府机构），而台湾地区可能作为地区类型实体。
                
                接下来是战略威胁分析。根据例子中的结构，需要分析该事件对威胁维度的影响。例如，对台湾的军售可能影响中国的军事对抗潜力、地缘战略态势等。威胁主体是美国，目标是中国，影响维度可能是军事对抗潜力或地缘战略态势。影响方向可能是正向或负向，比如增强台湾的军事能力可能对中国构成威胁，所以方向是正向对美国，负向对中国？需要仔细分析。
                
                国家实力评估方面，可能需要评估美国或台湾的军事指数变化，或者对中国的影响。例如，美国的军事指数可能因为军售而增强，而中国的地缘战略态势可能受到负面影响。
                
                事件关系方面，可能需要考虑与之前军售事件的时序关系，但当前文本只提到这是第六次，可能需要与其他事件关联，但如果没有具体时间或事件名称，可能暂时无法建立关系。或者，可以将此次军售作为后续事件，但需要更多信息。
                
                现在需要按照schema中的各个对象来构建JSON结构。例如：
                
                1. DS_PROP_event_DT_MilitaryIncident：描述该事件，包括主体、客体、时间、触发词等。
                2. DS_PROP_entityRelationship_DT_MilitaryIncident：将事件中的实体（如拜登政府、国会、台湾地区）与事件关联。
                3. DS_PROP_strategicThreat_DT_MilitaryIncident：分析该事件的战略威胁，涉及威胁主体、目标、影响维度等。
                4. DS_PROP_nationalPower_DT_MilitaryIncident：评估相关国家（如美国、台湾、中国）的综合实力变化。
                5. DS_PROP_nationalPowerChange_DT_MilitaryIncident：记录事件导致的国家实力变化。
                
                需要注意各个属性的填写是否符合schema的要求，例如枚举值、格式等。例如，威胁影响的等级必须是“严重”、“较高”等中的一个，强度是0-1的数值。
                
                现在开始逐步构建每个部分：
                
                首先，事件对象：
                
                Attr_name: "拜登政府计划对台军售11亿美元攻击性武器"
                
                Attr_subject: "拜登政府"
                
                Attr_domain: "政治/军事"
                
                Attr_source: "多名白宫知情人士透露" 或者需要来源名称，可能用户文本中没有明确来源，可能留空或标注“未提及”。
                
                Attr_triggerWord: "计划正式要求国会批准"
                
                Attr_description: "拜登政府计划向台湾出售价值约11亿美元的攻击性武器，包括'鱼叉'反舰导弹和短程空对空导弹。"
                
                Attr_time: "2022年8月"
                
                Attr_type: "对台军售计划"
                
                Attr_object: "国会批准的对台军售计划" 或者更具体，如台湾地区作为客体？
                
                Attr_location: "美国国内（国会）和台湾地区（军售对象）"
                
                可能需要更准确的地点描述，如美国国会所在地华盛顿特区，而军售对象是台湾地区。
                
                接下来是实体关系：
                
                例如，事件与拜登政府的关系：
                
                Attr_type: "政府机构"
                
                Attr_target: "拜登政府"
                
                Attr_name: "包含关系" （因为事件的主体是该实体）
                
                Attr_source: 上述事件名称
                
                同样，国会作为客体：
                
                Attr_type: "政府机构"
                
                Attr_target: "美国国会"
                
                Attr_name: "包含关系"
                
                还有台湾地区可能作为地区类型实体：
                
                Attr_type: "地区"
                
                Attr_target: "台湾地区"
                
                Attr_name: "包含关系"
                
                接下来是战略威胁分析：
                
                Attr_name: 同事件名称
                
                Attr_threatActor: "美国政府"
                
                Attr_threatTarget: "中华人民共和国"
                
                Attr_impactDimension: "军事对抗潜力" 或 "地缘战略态势"
                
                假设影响是增强台湾的军事能力，从而影响中国的军事对抗潜力，所以方向是负向对中国的军事对抗潜力，但对美国可能是正向？
                
                例如：
                
                Attr_impactDirection: "负向" （对中国的影响）
                
                Attr_impactIntensity: 0.8 （假设）
                
                Attr_impactLevel: "严重"
                
                Attr_impactBasis: "军售增强了台湾的攻击性武器，可能加剧地区军事紧张，影响中国的安全环境。"
                
                另外可能对台湾的地缘战略态势有正向影响，但主要威胁主体是美国，目标是中国。
                
                国家实力评估：
                
                例如，评估美国的国家实力：
                
                Attr_countryOrgName: "美国"
                
                Attr_militaryIndex: 可能是0.85（假设）
                
                但需要根据事件前后的变化，可能需要变化对象。
                
                或者，国家实力变化对象：
                
                Attr_countryOrgName: "中国"
                
                Attr_eventName: 上述事件名称
                
                Attr_economicResilienceChange: 可能影响较小，设为0.0
                
                Attr_militaryIndexChange: -0.1 （假设因台湾军力增强，中国需应对，可能视为负向）
                
                但需要具体分析，可能需要假设数值。
                
                这可能需要更多的领域知识，但根据用户提供的例子，可能需要合理推断。
                
                最后，事件关系可能需要与之前的军售事件关联，但如果没有具体事件名称，可能暂时无法建立。
                
                现在需要将所有这些信息按照schema的要求填入JSON结构，确保每个属性符合要求，例如枚举值正确，数值在范围内，字符串格式正确。
                
                可能还需要注意事件名称的一致性，确保在不同对象中引用的事件名称相同。
                
                现在开始构建JSON：
                
                首先，事件对象：
                
                {
                  "Attr_subject": "拜登政府",
                  "Attr_domain": "政治/军事",
                  "Attr_source": "白宫知情人士透露",
                  "Attr_triggerWord": "计划正式要求国会批准",
                  "Attr_description": "拜登政府计划向台湾出售价值约11亿美元的攻击性武器，包括'鱼叉'反舰导弹和短程空对空导弹。",
                  "Attr_time": "2022年8月",
                  "Attr_type": "对台军售计划",
                  "Attr_name": "拜登政府计划对台军售11亿美元攻击性武器",
                  "Attr_object": "台湾地区",
                  "Attr_location": "美国华盛顿特区（国会）及台湾地区"
                }
                
                实体关系：
                
                对于拜登政府：
                
                {
                  "Attr_type": "政府机构",
                  "Attr_target": "拜登政府",
                  "Attr_name": "包含关系",
                  "Attr_source": "拜登政府计划对台军售11亿美元攻击性武器"
                }
                
                国会：
                
                {
                  "Attr_type": "政府机构",
                  "Attr_target": "美国国会",
                  "Attr_name": "包含关系",
                  "Attr_source": "拜登政府计划对台军售11亿美元攻击性武器"
                }
                
                台湾地区：
                
                {
                  "Attr_type": "地区",
                  "Attr_target": "台湾地区",
                  "Attr_name": "包含关系",
                  "Attr_source": "拜登政府计划对台军售11亿美元攻击性武器"
                }
                
                战略威胁分析：
                
                {
                  "Attr_name": "拜登政府计划对台军售11亿美元攻击性武器",
                  "Attr_impactBasis": "军售增强了台湾的攻击性武器，可能加剧地区军事紧张，影响中国的安全环境。",
                  "Attr_threatTarget": "中华人民共和国",
                  "Attr_impactDirection": "负向",
                  "Attr_impactLevel": "严重",
                  "Attr_impactIntensity": "0.8",
                  "Attr_threatActor": "美国政府",
                  "Attr_impactDimension": "军事对抗潜力"
                }
                
                国家实力评估：
                
                可能需要评估美国和中国的情况，但根据schema，每个对象是一个国家的实力评估。例如：
                
                美国：
                
                {
                  "Attr_countryOrgName": "美国",
                  "Attr_economicResilience": "0.9",
                  "Attr_resourceSecurity": "0.85",
                  "Attr_diplomaticNetwork": "0.75",
                  "Attr_assessmentDate": "2022年8月",
                  "Attr_militaryIndex": "0.85",
                  "Attr_geopoliticalCoefficient": "0.7",
                  "Attr_technologyReserve": "0.8"
                }
                
                中国：
                
                {
                  "Attr_countryOrgName": "中华人民共和国",
                  "Attr_economicResilience": "0.8",
                  "Attr_resourceSecurity": "0.8",
                  "Attr_diplomaticNetwork": "0.7",
                  "Attr_assessmentDate": "2022年8月",
                  "Attr_militaryIndex": "0.75",
                  "Attr_geopoliticalCoefficient": "0.65",
                  "Attr_technologyReserve": "0.7"
                }
                
                但可能更相关的是国家实力变化：
                
                例如：
                
                {
                  "Attr_countryOrgName": "中华人民共和国",
                  "Attr_eventName": "拜登政府计划对台军售11亿美元攻击性武器",
                  "Attr_economicResilienceChange": "0.0",
                  "Attr_militaryIndexChange": "-0.05",
                  "Attr_geopoliticalCoefficientChange": "-0.1",
                  "Attr_technologyReserveChange": "0.0",
                  "Attr_diplomaticNetworkChange": "-0.05",
                  "Attr_resourceSecurityChange": "0.0"
                }
                
                但需要确保数值在-1到1之间，并且符合schema的要求。
                
                事件关系可能暂时没有其他事件需要关联，所以可能不需要填充。
                
                现在需要将所有这些整合到JSON结构中，按照用户提供的schema中的各个对象类型进行组织，并确保每个对象的属性符合要求。
                
                需要注意，用户提供的输入文本中没有提到之前的事件名称，因此事件关系可能暂时无法建立，除非假设之前的事件名称，但用户可能不需要。
                
                最后，检查所有属性是否正确，例如枚举值是否正确，数值格式是否为字符串且保留两位小数等。
                </think>
                
                ```json
                {
                  "DS_PROP_event_DT_MilitaryIncident": [
                    {
                      "Attr_subject": "拜登政府",
                      "Attr_domain": "政治/军事",
                      "Attr_source": "白宫知情人士透露",
                      "Attr_triggerWord": "计划正式要求国会批准",
                      "Attr_description": "拜登政府计划向台湾出售价值约11亿美元的攻击性武器，包括'鱼叉'反舰导弹和短程空对空导弹。",
                      "Attr_time": "2022年8月",
                      "Attr_type": "对台军售计划",
                      "Attr_name": "拜登政府计划对台军售11亿美元攻击性武器",
                      "Attr_object": "台湾地区",
                      "Attr_location": "美国华盛顿特区（国会）及台湾地区"
                    }
                  ],
                  "DS_PROP_entityRelationship_DT_MilitaryIncident": [
                    {
                      "Attr_type": "政府机构",
                      "Attr_target": "拜登政府",
                      "Attr_name": "包含关系",
                      "Attr_source": "拜登政府计划对台军售11亿美元攻击性武器"
                    },
                    {
                      "Attr_type": "政府机构",
                      "Attr_target": "美国国会",
                      "Attr_name": "包含关系",
                      "Attr_source": "拜登政府计划对台军售11亿美元攻击性武器"
                    },
                    {
                      "Attr_type": "地区",
                      "Attr_target": "台湾地区",
                      "Attr_name": "包含关系",
                      "Attr_source": "拜登政府计划对台军售11亿美元攻击性武器"
                    }
                  ],
                  "DS_PROP_strategicThreat_DT_MilitaryIncident": [
                    {
                      "Attr_name": "拜登政府计划对台军售11亿美元攻击性武器",
                      "Attr_impactBasis": "军售增强了台湾的攻击性武器，可能加剧地区军事紧张，影响中国的安全环境。",
                      "Attr_threatTarget": "中华人民共和国",
                      "Attr_impactDirection": "负向",
                      "Attr_impactLevel": "严重",
                      "Attr_impactIntensity": "0.8",
                      "Attr_threatActor": "美国政府",
                      "Attr_impactDimension": "军事对抗潜力"
                    }
                  ],
                  "DS_PROP_nationalPower_DT_MilitaryIncident": [
                    {
                      "Attr_countryOrgName": "美国",
                      "Attr_economicResilience": "0.90",
                      "Attr_resourceSecurity": "0.85",
                      "Attr_diplomaticNetwork": "0.75",
                      "Attr_assessmentDate": "2022年8月",
                      "Attr_militaryIndex": "0.85",
                      "Attr_geopoliticalCoefficient": "0.70",
                      "Attr_technologyReserve": "0.80"
                    },
                    {
                      "Attr_countryOrgName": "中华人民共和国",
                      "Attr_economicResilience": "0.80",
                      "Attr_resourceSecurity": "0.80",
                      "Attr_diplomaticNetwork": "0.70",
                      "Attr_assessmentDate": "2022年8月",
                      "Attr_militaryIndex": "0.75",
                      "Attr_geopoliticalCoefficient": "0.65",
                      "Attr_technologyReserve": "0.70"
                    }
                  ],
                  "DS_PROP_nationalPowerChange_DT_MilitaryIncident": [
                    {
                      "Attr_countryOrgName": "中华人民共和国",
                      "Attr_eventName": "拜登政府计划对台军售11亿美元攻击性武器",
                      "Attr_economicResilienceChange": "0.00",
                      "Attr_militaryIndexChange": "-0.05",
                      "Attr_geopoliticalCoefficientChange": "-0.10",
                      "Attr_technologyReserveChange": "0.00",
                      "Attr_diplomaticNetworkChange": "-0.05",
                      "Attr_resourceSecurityChange": "0.00"
                    }
                  ]
                }
                ```
                """;
        List<LLMResult> texts = new ArrayList<>();
        String txt = "2022 年 8 月 15 日 10:30，美国国会众议院议长佩洛西不顾中国政府多次严正警告，公然窜访中国台湾地区，严重违反一个中国原则，破坏台海和平稳定；中国政府对此表示强烈谴责和坚决反对，并采取一系列反制措施维护国家主权和领土完整";
        LLMResult llmResult = new LLMResult(json1, txt);
        texts.add(llmResult);

        String txt2 = "2022 年 1 月 30 日，美国海军 “里根” 号航母从日本横须贺海军基地（坐标：35°12′13″N，139°40′44″E）离港；针对该动态，中国方面派出兵力对其进行警戒与侦巡，以维护台海周边及西太平洋地区安全稳定";
        LLMResult llmResult2 = new LLMResult(json2, txt2);
        texts.add(llmResult2);

        String txt3 = "2022 年 6 月 24 日，美海军 1 架 P-8A 反潜巡逻机自南向北飞越台湾海峡。";
        LLMResult llmResult3 = new LLMResult(json3, txt3);
        texts.add(llmResult3);

        String txt4 = "2022 年 2 月 26 日，美海军 “拉尔夫・约翰逊” 号导弹驱逐舰自南向北穿越台湾海峡，全程开启 AIS 信号，示威和政治秀的意味明显。";
        LLMResult llmResult4 = new LLMResult(json4, txt4);
        texts.add(llmResult4);

        String txt5 = "2022 年 8 月，多名白宫知情人士透露，拜登政府计划正式要求国会批准一项价值约 11 亿美元的对台军售，包括 “鱼叉” 反舰导弹、短程空对空导弹等攻击性武器。这将是拜登任内第六次对台军售，也是 2022 年以来美方的第五次对台军售。";
        LLMResult llmResult5 = new LLMResult(json5, txt5);
        texts.add(llmResult5);
        return texts;
    }

}
