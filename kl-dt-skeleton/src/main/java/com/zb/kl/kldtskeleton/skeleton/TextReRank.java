package com.zb.kl.kldtskeleton.skeleton;

import ai.onnxruntime.*;
import java.nio.LongBuffer;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import ai.djl.huggingface.tokenizers.Encoding;
import ai.djl.huggingface.tokenizers.HuggingFaceTokenizer;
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
import lombok.AccessLevel;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * .
 *
 * @author wangyuzhu
 * @since 2025-08-26
 */
@Slf4j

@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
@KLConfigurationTables(definitions = {
        @KLConfigurationTable(code = "rankModelSet", name = "rankModel配置", description = "rankModel配置", order = 1002, items = {
                @KLFieldDefinition(code = "modelPath", name = "model路径", dataType = "STRING", description = "model路径", ordinal = 1, extraInfos = {"isRequired:true"})
        })
})
@KLDigitalTwin(code = "TextReRank", name = "块列表排序", description = "对块列表进行排序")//,disable = true)
public class TextReRank extends ArithmeticModel{
//public class TextReRank {
    private OrtEnvironment env;
    private OrtSession session;
    private HuggingFaceTokenizer tokenizer;
    private String modelType; // "bge" or "qwen"
//    private QwenTokenizer tokenizer;

    // 初始化ONNX环境和模型
    public void initialize(String modelPath, String tokenizerPath,String modelType) throws Exception {
        // 创建ONNX环境
        env = OrtEnvironment.getEnvironment();
        this.modelType = modelType;

        // 配置会话选项
        OrtSession.SessionOptions sessionOptions = new OrtSession.SessionOptions();
        // 可选：启用GPU加速（如果可用）
        // sessionOptions.addCUDA(0);

        // 加载ONNX模型
        session = env.createSession(modelPath, sessionOptions);

        // 加载tokenizer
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
        fields.add(new FieldDefinition("doc",DataType.STRING.name()));
        fields.add(new FieldDefinition("score",DataType.FLOAT.name()));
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
    public DataSet rerank(String query, int topK, List<String> documents) throws Exception {
        DataSet dataSet=cre_dataset();

        for (int i = 0; i < documents.size(); i++) {
            String doc = documents.get(i);
            float score = inference(query, doc);
            dataSet.addRow(singleResult(i, doc, score));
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


    // 主函数 - 使用示例
    public void main(String[] args) throws Exception {

        //[{"score":-1.6230729,"index":0,"doc":"机器学习是人工智能的一个分支"},{},]

        TextReRank reranker = new TextReRank();

        try {
            // 初始化模型和分词器
//            String modelPath = "D:/work/knowledge_base_system/rerank_models/Qwen3-Reranker-0_6B/onnx/model.onnx";
////            String tokenizerPath = "D:/work/knowledge_base_system/rerank_models/Qwen3-Reranker-0_6B/tokenizer.json";
//            String tokenizerPath = "D:/work/knowledge_base_system/rerank_models/Qwen3-Reranker-0_6B/tokenizer2.json";
//            reranker.initialize(modelPath, tokenizerPath,"qwen");
            String modelPath = "D:/work/knowledge_base_system/rerank_models/bge-reranker-base/onnx/model.onnx";
            String tokenizerPath = "D:/work/knowledge_base_system/rerank_models/bge-reranker-base/tokenizer.json";
            reranker.initialize(modelPath, tokenizerPath, "bge");

            // 示例查询和文档
            String query = "人工智能是什么？";
            List<String> documents = Arrays.asList(
                    "机器学习是人工智能的一个分支",
                    "人工智能是模拟人类智能的计算机系统",
                    "Java是一种编程语言，广泛用于企业开发",
                    "深度学习利用神经网络处理复杂模式识别"
            );

//            System.out.println("查询: " + query);
//            System.out.println("原始文档:");
            for (int i = 0; i < documents.size(); i++) {
                System.out.println(i + ": " + documents.get(i));
            }

            // 执行重排序
            DataSet rankedResults = reranker.rerank(query,2, documents);
            for(KVCollection kk :rankedResults.getData()){
//                JSONArray jsonObject= kk.get("doc");
            }
            // 输出结果
//            System.out.println("重排序结果:");
//            for (int i = 0; i < rankedResults.size(); i++) {
//                RankedDocument doc = rankedResults.get(i);
//                System.out.println((i + 1) + ": " + doc);
//            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                reranker.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }


    }

}