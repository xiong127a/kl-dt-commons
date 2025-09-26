package com.zb.kl.kldtskeleton.skeleton;

import ai.onnxruntime.*;
import java.nio.LongBuffer;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import ai.djl.huggingface.tokenizers.Encoding;
import ai.djl.huggingface.tokenizers.HuggingFaceTokenizer;
import cn.hutool.core.util.StrUtil;
import com.google.common.collect.Lists;
import com.zb.kl.kldtmetadata.metadata.DataSchemaDefinition;
import com.zb.kl.kldtmetadata.metadata.FieldDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLConfigurationTable;
import com.zb.kl.kldtmetadata.metadata.annotations.KLConfigurationTables;
import com.zb.kl.kldtmetadata.metadata.annotations.KLDigitalTwin;
import com.zb.kl.kldtmetadata.metadata.annotations.KLFieldDefinition;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.kldtmetadata.types.basictypes.BasicInteger;
import com.zb.kl.kldtmetadata.types.basictypes.BasicString;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtmetadata.types.collections.KVCollectionList;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * .
 *
 * @author wangyuzhu
 * @since 2025-08-26
 */
@Slf4j

/*@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
@KLConfigurationTables(definitions = {
        @KLConfigurationTable(code = "rankModelSet", name = "rankModel配置", description = "rankModel配置", order = 1002, items = {
                @KLFieldDefinition(code = "modelPath", name = "model路径", dataType = "STRING", description = "model路径", ordinal = 1, extraInfos = {"isRequired:true"})
        })
})
@KLDigitalTwin(code = "TextReRank", name = "块列表排序", description = "对块列表进行排序")//,disable = true)*/
//public class TextReRank extends ArithmeticModel{
@Component
public class TextReRank {
    private OrtEnvironment env;
    private OrtSession session;
    private HuggingFaceTokenizer tokenizer;

    @Value("${knowledge.rerank.modelPath:}")
    private String modelPath;

    @Value("${knowledge.rerank.tokenizerPath:}")
    private String tokenizerPath;

    @Value("${knowledge.rerank.modelType:}")
    private String modelType; // "bge" or "qwen"
//    private QwenTokenizer tokenizer;


    // 初始化ONNX环境和模型
    @PostConstruct
    public void initialize() throws Exception {
        // 创建ONNX环境
        env = OrtEnvironment.getEnvironment();

        // 配置会话选项
        OrtSession.SessionOptions sessionOptions = new OrtSession.SessionOptions();
        // 可选：启用GPU加速（如果可用）
        // sessionOptions.addCUDA(0);

        // 加载ONNX模型
        session = env.createSession(modelPath, sessionOptions);

        // 加载tokenizer
        if (StrUtil.isEmpty(tokenizerPath) || StrUtil.isEmpty(modelPath) || StrUtil.isEmpty(modelType)) {
            log.error("启动重排模型需要的文件不存在! 请检查配置...");
            return;
        }
        Path tokenizerJsonPath = Paths.get(tokenizerPath);
        tokenizer = HuggingFaceTokenizer.newInstance(tokenizerJsonPath);
//        tokenizer=new Tokenizer(tokenizerJsonPath);
//        tokenizer = QwenTokenizer.newInstance(tokenizerPath);
        System.out.println("模型和分词器加载成功");
    }

    // 预处理输入文本
    private Map<String, OnnxTensor> preprocessInput(String query, String document) throws Exception {
        // 组合查询和文档
        String combinedText = "[CLS] " + query + " [SEP] " + document + " [SEP]";

        if(modelType.contains("qwen")){
//        if ("qwen".equalsIgnoreCase(modelType)) {
            // Qwen模型使用特定的特殊token格式
//            combinedText = "<|im_start|>query\n" + query + "<|im_end|>\ndocument\n" + document + "<|im_end|>";
            combinedText = "<|im_start|>query\n" + query + "<|im_end|>document\n" + document + "<|im_end|>";
        } else {
            // BGE模型使用BERT风格的特殊token
            combinedText = "[CLS] " + query + " [SEP] " + document + " [SEP]";
        }

        Encoding encoding = tokenizer.encode(combinedText);
        List<String> ts = Arrays.stream(encoding.getTokens()).toList();
//        System.out.println(ts);

        // 获取token IDs和attention mask
        long[] tokenIds = encoding.getIds();
        long[] attentionMask = encoding.getAttentionMask();
        // 创建注意力掩码
        long seqLength = tokenIds.length;
        Arrays.fill(attentionMask, 1L);
        long[] inputIdsArray=tokenIds;
        long[] shape = {1, seqLength};
        // 为Qwen模型生成position_ids
        long[] positionIds = new long[(int) seqLength];
        for (int i = 0; i < seqLength; i++) {
            positionIds[i] = i; // position_ids 通常是 [0, 1, 2, ..., seq_length-1]
        }

        // 创建ONNX Tensor
        OnnxTensor inputIdsTensor = OnnxTensor.createTensor(env, LongBuffer.wrap(inputIdsArray), shape);
        OnnxTensor attentionMaskTensor = OnnxTensor.createTensor(env, LongBuffer.wrap(attentionMask), shape);
        OnnxTensor positionIdsTensor = OnnxTensor.createTensor(env, LongBuffer.wrap(positionIds), shape); // 新增的position_ids tensor
        // 准备输入Map
        Map<String, OnnxTensor> inputs = new HashMap<>();
        inputs.put("input_ids", inputIdsTensor);
        inputs.put("attention_mask", attentionMaskTensor);

        // 根据模型类型添加输入
        if(modelType.contains("qwen")){
//        if ("qwen".equalsIgnoreCase(modelType)) {
            // 对于Qwen模型，添加position_ids输入。
            // 注意：输入名称需要根据模型实际情况调整，有时可能是"position_ids"或类似名称。
            // 如果模型输入名称不是"position_ids"，请替换为正确的名称。
            inputs.put("position_ids", positionIdsTensor);
        }

        return inputs;
    }



    // 执行推理
    public float inference(String query, String document) throws Exception {
        Map<String, OnnxTensor> inputs = preprocessInput(query, document);

        try (OrtSession.Result results = session.run(inputs)) {
            // 获取输出 - 根据实际模型调整输出名称
            OnnxTensor outputTensor = (OnnxTensor) results.get(0);
//            float[][] scores = (float[][]) outputTensor.getValue();

            if ("qwen".equalsIgnoreCase(modelType)) {
                float[][][] scores = (float[][][]) outputTensor.getValue();
                // Qwen模型输出处理
                return scores[0][0][0];
            } else {
                // BGE模型输出处理
                float[][] scores = (float[][]) outputTensor.getValue();
                return scores[0][0]; // 假设第二个值是相关性分数
            }


            // 假设输出是二维数组 [batch_size, num_classes]
            // 这里取第二个值作为相关性分数（假设二分类：索引0是不相关，索引1是相关）
//            return scores[0][0];
        } finally {
            // 清理资源
            for (OnnxTensor tensor : inputs.values()) {
                tensor.close();
            }
        }
    }

    public DataSet cre_dataset(){
        DataSet chunks = new DataSet();
        List<FieldDefinition> fields = new ArrayList<>();
//        fields.add(new FieldDefinition("json", DataType.JSON.name()));
//        fields.add(new FieldDefinition("json",DataType.DATASET.name()));
        fields.add(new FieldDefinition("index", DataType.INT.name()));
        fields.add(new FieldDefinition("code",DataType.STRING.name()));
        fields.add(new FieldDefinition("score",DataType.FLOAT.name()));
        fields.add(new FieldDefinition("chunktext",DataType.STRING.name()));
        fields.add(new FieldDefinition("startoffset",DataType.INT.name()));
        fields.add(new FieldDefinition("endoffset",DataType.INT.name()));
//        fields.add(new FieldDefinition("isparent",DataType.INT.name()));
        fields.add(new FieldDefinition("fulltextentitycode",DataType.STRING.name()));
//        fields.add(new FieldDefinition("knnDist",DataType.FLOAT.name()));
//        fields.add(new FieldDefinition("doc",DataType.STRING.name()));
//        fields.add(new FieldDefinition("score",DataType.FLOAT.name()));
        DataSchemaDefinition D = new DataSchemaDefinition(fields);

        chunks.setSchema(D);
        return chunks;
    }

    public JSONObject singleResult(int index, String chunk, float score){
        JSONObject r=new JSONObject();
        JSONObject jj = new JSONObject();
//        jj.put("json",index);
        jj.put("index",index);
        jj.put("doc",chunk);
        jj.put("score",score);
//        r.put("json",jj);
        return jj;
    }
    //[{"score":-1.6230729,"index":0,"doc":"机器学习是人工智能的一个分支"},{},]
    // 对多个文档进行重排序
    public DataSet rerank(String query, int topK, JSONArray documents) throws Exception {
        DataSet dataSet=cre_dataset();
        for (int i = 0; i < documents.length(); i++) {
            JSONObject hit = documents.getJSONObject(i);
            JSONObject source = new JSONObject();
//            JSONObject source = hit.getJSONObject("source");
            source.put("index",i);
            source.put("code",hit.getString("code"));
            source.put("chunktext",hit.getString("chunktext"));
            source.put("startoffset",hit.getInt("startoffset"));
            source.put("endoffset",hit.getInt("endoffset"));
            source.put("fulltextentitycode",hit.getString("fulltextentitycode"));

            float score = inference(query, source.getString("chunktext"));
            source.put("score",score);
//            source.put("knnDist",hit.getBigDecimal("knnDist"));
            dataSet.addRow(source);
        }
        // 按分数降序排序
        JSONObject jsonObject=new JSONObject();
        jsonObject.put("code","score");
        jsonObject.put("ascending",false);
        dataSet.sort(jsonObject);
//        rankedDocs.sort((d1, d2) -> Float.compare(d2.score, d1.score));
        int dataLen=dataSet.getRowCount();
        if(dataLen==topK) return dataSet;

        return dataSet.topNToNewDataSet(topK);
    }

    // 关闭资源
    public void close() throws Exception {
        if (session != null) {
            session.close();
        }
    }
}