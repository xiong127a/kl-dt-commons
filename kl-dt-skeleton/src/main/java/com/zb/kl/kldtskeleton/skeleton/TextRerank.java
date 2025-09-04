package com.zb.kl.kldtskeleton.skeleton;

import cn.hutool.core.util.StrUtil;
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
import org.json.JSONObject;
import org.json.simple.parser.JSONParser;
import org.springframework.web.bind.annotation.RequestBody;

import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;
import ai.djl.Model;
import ai.djl.huggingface.tokenizers.HuggingFaceTokenizer;
import ai.djl.huggingface.tokenizers.Encoding;
import ai.djl.inference.Predictor;
import ai.djl.ndarray.NDArray;
import ai.djl.ndarray.NDList;
import ai.djl.ndarray.NDManager;
import ai.djl.translate.Batchifier;
import ai.djl.translate.TranslateException;
import ai.djl.translate.Translator;
import ai.djl.translate.TranslatorContext;
import ai.djl.util.Pair;
import ai.djl.MalformedModelException;

/**
 * .
 *
 * @author wangyuzhu
 * @since 2025-08-26
 */
@Slf4j
@KLDigitalTwin(code = "TextRerank", name = "块列表排序", description = "对块列表进行排序",disable = true)
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
@KLConfigurationTables(definitions = {
        @KLConfigurationTable(code = "rankModelSet", name = "rankModel配置", description = "rankModel配置", order = 1002, items = {
                @KLFieldDefinition(code = "modelPath", name = "model路径", dataType = "STRING", description = "model路径", ordinal = 1, extraInfos = {"isRequired:true"})
        })
})
public class TextRerank extends DigitalTwin implements AutoCloseable{
//public class TextRerank implements AutoCloseable{
    private final HuggingFaceTokenizer tokenizer;
    private final Predictor<Pair<String, String>, Float> predictor;
    private final Model model;
    private final String modelPath;
    @KLServiceDefinition(code = "reRank", name = "块排序", description = "对检索出的块排序")
    @KLServiceResult(code = "result", name = "执行结果", description = "排序完的块列表", dataType = "STRING")
    public List<Map.Entry<String, Float>> textRerank(
            @KLServiceParameter(code = "String", name = "搜索文本", description = "搜索文本", dataType = "String", extraInfos = {"isRequired:true"}) @RequestBody(required = true) String query,
            @KLServiceParameter(code = "String", name = "块列表", description = "搜索出的块列表", dataType = "Array", extraInfos = {"isRequired:true"}) @RequestBody(required = true) List<String> chunks ) throws Exception {
        log.info("开始执行块列表排序");
//        List<String> sortchunks = new ArrayList<>();
//        String modelPath = "D:/work/knowledge_base_system/rerank_models/bge-reranker-large";
        if(StrUtil.isEmpty(query)){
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

        if (!settingInfo.has("rankModelSet") || settingInfo.getJSONArray("rankModelSet").isEmpty()) {
            throw StatusCodeException.error(StatusCode.E_NOT_FOUND, String.format("请先配置重排序模型信息", ThreadLocalUtil.getEntityCode()));
        }
        JSONObject chunkset = settingInfo.getJSONArray("rankModelSet").getJSONObject(0);
        String modelPath=chunkset.getString("modelPath");

        List<Map.Entry<String, Float>> rankedWithScores = null;
        try (TextRerank reranker = new TextRerank(modelPath)) {

            System.out.println("原始文档顺序: " + chunks);

            // 打印带得分的排序结果
            rankedWithScores = reranker.rerankWithScores(query, chunks);

        } catch (IOException | MalformedModelException e) {
            System.err.println("初始化重排器失败: " + e.getMessage());
            e.printStackTrace();
        }

        return rankedWithScores;
    }
    public TextRerank(String modelPath) throws IOException, MalformedModelException {
        this.modelPath = modelPath;
//        logger.info("Initializing TextReranker with DJL from: {}", modelPath);
        // 检查模型文件是否存在
        if (!Files.exists(Paths.get(modelPath))) {
            throw new IOException("模型路径不存在: " + modelPath);
        }

        // 检查必要的模型文件
        checkModelFiles(modelPath);
        int max_len = 512;
        JSONParser parser = new JSONParser();
        try (FileReader reader = new FileReader(modelPath+"/config.json")) {
            org.json.simple.JSONObject obj = (org.json.simple.JSONObject) parser.parse(reader);

            if(obj.containsKey("max_position_embeddings")){
                max_len=(int) obj.get("max_position_embeddings");
            }
            System.out.println();
        } catch (Exception e) {
            e.printStackTrace();
        }

        // 初始化分词器 - 启用填充以确保相同长度
        this.tokenizer = HuggingFaceTokenizer.builder()
                .optTokenizerPath(Paths.get(modelPath))
                .optPadding(true)
                .optTruncation(true)
                .optMaxLength(max_len)  // 设置最大长度
                .build();

        // 创建模型实例
        List<String> a = Arrays.asList(modelPath.split("/"));
        this.model = Model.newInstance(a.get(a.size()-1));

        // 从本地路径加载模型
        model.load(Paths.get(modelPath));

        // 创建预测器
        this.predictor = model.newPredictor(new CrossEncoderTranslator());
    }

    // 检查必要的模型文件
    private void checkModelFiles(String modelPath) throws IOException {
        Path path = Paths.get(modelPath);

        // 检查必要的文件
        List<String> a = Arrays.asList(modelPath.split("/"));
        String modelfile = a.get(a.size()-1)+".pt";
        String[] requiredFiles = {modelfile, "config.json", "tokenizer.json"};
//        String[] requiredFiles = {"pytorch_model.bin", "config.json", "tokenizer.json"};
        List<String> missingFiles = new ArrayList<>();

        for (String file : requiredFiles) {
            if (!Files.exists(path.resolve(file))) {
                missingFiles.add(file);
            }
        }

        if (!missingFiles.isEmpty()) {
            throw new IOException("模型文件不完整，缺少: " + String.join(", ", missingFiles));
        }
    }

    // 对单个(query, document)对评分
    public float score(String query, String document) throws TranslateException {
        try {
            return predictor.predict(new Pair<>(query, document));
        } catch (TranslateException e) {
            System.err.printf("评分失败 (query=%s, doc=%s): %s%n",
                    query, document.substring(0, Math.min(50, document.length())), e.getMessage());
            throw e;
        }
    }

    // 带置信度的重排序
    public List<Map.Entry<String, Float>> rerankWithScores(String query, List<String> documents) {
        Map<String, Float> scores = new HashMap<>();
        for (String doc : documents) {
            try {
                scores.put(doc, score(query, doc));
            } catch (TranslateException e) {
                System.err.println("评分失败: " + e.getMessage());
                scores.put(doc, -1000.0f); // 出错时给低分
            }
        }

        // 转换为列表并按得分排序
        return scores.entrySet().stream()
                .sorted(Map.Entry.<String, Float>comparingByValue().reversed())
                .collect(Collectors.toList());
    }

//    @Override
    public void close() {
        try {
            if (predictor != null) {
                predictor.close();
            }
            if (model != null) {
                model.close();
            }
        } catch (Exception e) {
            System.err.println("关闭资源失败: " + e.getMessage());
        }
    }

    // 自定义Translator处理文本 - 修复输入问题
    private class CrossEncoderTranslator implements Translator<Pair<String, String>, Float> {

        @Override
        public NDList processInput(TranslatorContext ctx, Pair<String, String> input) {
            NDManager manager = ctx.getNDManager();

            try {
                // 使用分词器编码两个句子
                Encoding encoding = tokenizer.encode(input.getKey(), input.getValue());

                // 获取input_ids
                long[] inputIds = encoding.getIds();

                // 创建输入张量
                NDArray inputIdsArray = manager.create(inputIds);

                // 添加批次维度
                return new NDList(inputIdsArray.expandDims(0));
            } catch (Exception e) {
                throw new RuntimeException("处理输入失败: " + e.getMessage(), e);
            }
        }

        @Override
        public Float processOutput(TranslatorContext ctx, NDList list) {
            try {
                // 模型输出为相关性分数
                NDArray logits = list.get(0);

                // 将数据复制到新的管理器以确保资源不被关闭
                try (NDManager newManager = NDManager.newBaseManager()) {
                    NDArray detached = logits.toDevice(newManager.getDevice(), false);
                    return detached.toFloatArray()[0];
                }
            } catch (Exception e) {
                throw new RuntimeException("处理输出失败: " + e.getMessage(), e);
            }
        }

        @Override
        public Batchifier getBatchifier() {
            // 返回null禁用批量处理，避免形状不匹配问题
            return null;
        }
    }

}
