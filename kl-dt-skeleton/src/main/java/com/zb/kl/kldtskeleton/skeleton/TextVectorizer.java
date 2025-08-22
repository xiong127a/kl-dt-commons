package com.zb.kl.kldtskeleton.skeleton;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONUtil;
import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntityConfig;
import com.zb.kl.kldtmetadata.metadata.annotations.*;
import com.zb.kl.kldtskeleton.entity.LocalStoreInfo;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import lombok.AccessLevel;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.List;
import java.util.Map;

/**
 * @Author: wyt
 * @CreateTime: 2025-08-12  16:16
 * @Description: TODO
 */

@Slf4j
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
@KLConfigurationTables(definitions = {
        @KLConfigurationTable(code = "vectorizer", name = "文本向量配置", description = "文本向量配置", order = 1002, items = {
                @KLFieldDefinition(code = "apiUrl", name = "服务器地址", dataType = "STRING", description = "提供文本向量嵌入服务的服务器地址", ordinal = 1, extraInfos = {"isRequired:true"}),
                @KLFieldDefinition(code = "apiPath", name = "接口路径", dataType = "STRING", description = "嵌入服务的具体接口路径", ordinal = 2, extraInfos = {"isRequired:true"}),
                @KLFieldDefinition(code = "model", name = "嵌入模型", dataType = "STRING", description = "嵌入模型名称", ordinal = 3, extraInfos = {"isRequired:true"}),
                @KLFieldDefinition(code = "apiKey", name = "认证密钥", dataType = "STRING", description = "API访问密钥-用于服务认证", ordinal = 4, extraInfos = {"isRequired:true"}),
                @KLFieldDefinition(code = "dim", name = "向量维度", dataType = "INT", description = "生成向量的维度大小", ordinal = 5, extraInfos = {"isRequired:false"})
        })
})
@KLDigitalTwin(code = "TextVectorizer", name = "文本向量化", description = "将文本语句转换为稠密数值数组")
public class TextVectorizer extends DigitalTwin{

        @KLServiceDefinition(code = "vectorize", name = "文本向量化", description = "文本向量化")
        @KLServiceResult(code = "result", name = "执行结果", description = "向量结果", dataType = "JSON")
        public JSONObject vectorize(@KLServiceParameter(code = "text", name = "文本数组", description = "文本字符串数组", dataType = "STRING_ARRAY", extraInfos = {"isRequired:true"}) List<String> texts) throws Exception{
                if(texts == null || texts.isEmpty()){
                        throw new StatusCodeException(StatusCode.E_INVALID_PARAM, "text is null");
                }
                LocalStoreInfo storeInfo = ThreadLocalUtil.getLocalStoreInfo();
                if (storeInfo == null) {
                        throw new StatusCodeException(StatusCode.E_LACK_PARAMS, "LocalStoreInfo is null");
                }
                DigitalTwinEntityConfig configuration = entityConfigMapper.getByEntityCode(storeInfo.getEntityCode());
                if (configuration == null || StringUtils.isBlank(configuration.getConfigInfo())) {
                        throw new StatusCodeException(StatusCode.E_INVALID_PARAM, "Configuration is null");
                }
                JSONObject settingInfo = new JSONObject(configuration.getConfigInfo());

                if (!settingInfo.has("vectorizer") || settingInfo.getJSONArray("vectorizer").isEmpty()) {
                        throw StatusCodeException.error(StatusCode.E_NOT_FOUND, String.format("请先配置该实体[%s] 向量地址", ThreadLocalUtil.getEntityCode()));
                }
                JSONObject vectorizer = settingInfo.getJSONArray("vectorizer").getJSONObject(0);
                String apiUrl = vectorizer.getString("apiUrl");
                String apiPath = vectorizer.getString("apiPath");
                String model = vectorizer.getString("model");
                String apiKey = vectorizer.getString("apiKey");
                int dim = vectorizer.getInt("dim");
                if(StrUtil.isEmpty(apiUrl) || StrUtil.isEmpty(apiPath) || StrUtil.isEmpty(model) || StrUtil.isEmpty(apiKey)){
                        throw new StatusCodeException(StatusCode.E_INVALID_PARAM, "Incomplete configuration information !");
                }

                // 字符向量化
                String url = apiUrl + apiPath;
                Map<String,  Object> param = Map.of("model", model, "input", texts);
                HttpRequest request = HttpRequest.post(url)
                        .header("Content-Type", "application/json").header("Authorization", apiKey)
                        .body(JSONUtil.toJsonStr( param));
                try (HttpResponse response = request.execute()) {
                        String result = response.body();
//                        JSONObject embeddingJson = json.getJSONArray("data").getJSONObject(0);
//                        if(embeddingJson == null){
//                                throw new StatusCodeException(StatusCode.E_INVALID_PARAM, "embeddingJson is null");
//                        }
//                        embeddingJson.getJSONArray("embedding");
                    return new JSONObject( result);
                }
        }
}
