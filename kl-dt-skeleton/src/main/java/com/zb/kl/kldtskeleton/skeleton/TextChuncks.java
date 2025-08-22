package com.zb.kl.kldtskeleton.skeleton;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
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
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.xml.sax.ContentHandler;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.sourceforge.tess4j.Tesseract;

/**
 * .
 *
 * @author qianyue
 * @since 2025-08-14
 */
@Slf4j
@KLDigitalTwin(code = "TextChuncks", name = "文本分块", description = "对文件内容进行分块")
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
@KLConfigurationTables(definitions = {
        @KLConfigurationTable(code = "chunkset", name = "chunk配置", description = "chunk大小设置", order = 1002, items = {
                @KLFieldDefinition(code = "MAX_CHUNK_SIZE", name = "通用模式分块最大长度", dataType = "INT", description = "通用模式分块最大长度", ordinal = 1, extraInfos = {"isRequired:true"}),
                @KLFieldDefinition(code = "MIN_CHUNK_SIZE", name = "通用模式分块最小长度", dataType = "INT", description = "通用模式分块最小长度", ordinal = 2, extraInfos = {"isRequired:true"}),
                @KLFieldDefinition(code = "P_MAX", name = "父块最大长度", dataType = "INT", description = "父子模式分块父块最大长度", ordinal = 2, extraInfos = {"isRequired:true"}),
                @KLFieldDefinition(code = "GENERAL_IDENTIFIER", name = "通用分块标识符", dataType = "STRING", description = "通用分块标识符", ordinal = 3, extraInfos = {"isRequired:true"}),
                @KLFieldDefinition(code = "P_MIN", name = "父块最小长度", dataType = "INT", description = "父子模式分块父块最小长度", ordinal = 4, extraInfos = {"isRequired:true"}),
                @KLFieldDefinition(code = "OVERLAP_SIZE", name = "OVERLAP_SIZE", dataType = "INT", description = "通用模式分块重叠大小", ordinal = 5, extraInfos = {"isRequired:true"}),
                @KLFieldDefinition(code = "C_MAX", name = "子块最大长度", dataType = "INT", description = "父子模式分块子块最大长度", ordinal = 6, extraInfos = {"isRequired:true"}),
                @KLFieldDefinition(code = "C_MIN", name = "子块最小长度", dataType = "INT", description = "父子模式分块子块最小长度", ordinal = 7, extraInfos = {"isRequired:true"}),
                @KLFieldDefinition(code = "PARENT_IDENTIFIER", name = "父块标识符", dataType = "STRING", description = "父子模式分块父块标识符", ordinal = 3, extraInfos = {"isRequired:true"}),
                @KLFieldDefinition(code = "CHILD_IDENTIFIER", name = "子块标识符", dataType = "STRING", description = "父子模式分块子块标识符", ordinal = 3, extraInfos = {"isRequired:true"}),
//                @KLFieldDefinition(code = "COMPLIANCE_THRESHOLD", name = "父块比例阈值", dataType = "DOUBLE", description = "父子模式分块合规父块比例与之", ordinal = 8, extraInfos = {"isRequired:true"}),
                @KLFieldDefinition(code = "P_OVERLAP_SIZE", name = "P_OVERLAP_SIZE", dataType = "INT", description = "父子模式分块父块重叠大小", ordinal = 9, extraInfos = {"isRequired:true"})
        })
})

public class TextChuncks extends DigitalTwin {
//public class TextChuncks {

    @KLServiceDefinition(code = "generalchunks", name = "通用模式分块", description = "通用模式分块")
    @KLServiceResult(code = "result", name = "执行结果", description = "文本内容", dataType = "json")
    public List<TextChunk> generalchunks(
            @KLServiceParameter(code = "String", name = "文本", description = "源数据解析后的文本", dataType = "String", extraInfos = {"isRequired:true"}) @RequestBody(required = true) String rawText,
            @KLServiceParameter(code = "JSONObject", name = "文本", description = "源数据解析后的文本", dataType = "String", extraInfos = {"isRequired:true"}) @RequestBody(required = true) JSONObject chunkset) throws Exception {
        log.info("开始执行文本提取");
        int MAX_CHUNK_SIZE = chunkset.getInt("MAX_CHUNK_SIZE");
        String GENERAL_IDENTIFIER = chunkset.getString("GENERAL_IDENTIFIER");
        int MIN_CHUNK_SIZE = chunkset.getInt("MIN_CHUNK_SIZE");
        int OVERLAP_SIZE = chunkset.getInt("OVERLAP_SIZE");
        // 1. 分割符\n\s*\n|。|\r?\n切割
        List<TextChunk> chunks = splitParagraphs(rawText,GENERAL_IDENTIFIER);
        // 2. 小块合并
        List<TextChunk> finalChunks = new ArrayList<>();
        finalChunks = mergeSmallChunks(chunks, rawText.length(),MAX_CHUNK_SIZE,MIN_CHUNK_SIZE);

        // 3. 生成块元数据
        addOverlapMetadata(finalChunks,OVERLAP_SIZE);
        // 4. 输出结果
//        saveChunks(finalChunks, "output_chunks.json");
//        System.out.println("处理完成! 共生成 " + finalChunks.size() + " 个文本块");
        return finalChunks;
    }
    @KLServiceDefinition(code = "parentchildchunk", name = "父子模式分块", description = "父子模式分块")
    @KLServiceResult(code = "result", name = "执行结果", description = "文本内容", dataType = "STRING")
    public List<ParentChunk> parentchildchunk(
            @KLServiceParameter(code = "String", name = "文本", description = "源数据解析后的文本", dataType = "String", extraInfos = {"isRequired:true"}) @RequestBody(required = true) String rawText,
            @KLServiceParameter(code = "JSONObject", name = "文本", description = "源数据解析后的文本", dataType = "String", extraInfos = {"isRequired:true"}) @RequestBody(required = true) JSONObject chunkset) throws Exception {
        log.info("开始执行文  本提取");

        int P_MIN = chunkset.getInt("P_MIN");
        int C_MAX = chunkset.getInt("C_MAX");
        int P_MAX = chunkset.getInt("P_MAX");
        int C_MIX = chunkset.getInt("C_MIX");
        String PARENT_IDENTIFIER = chunkset.getString("PARENT_IDENTIFIER");
        String CHILD_IDENTIFIER = chunkset.getString("CHILD_IDENTIFIER");
        int P_OVERLAP_SIZE = chunkset.getInt("P_OVERLAP_SIZE");

        // 2. 按分隔符切分 "\\n\\s*\\n"
        List<ParentChunk> initialParentChunks = splitByDelimiters(rawText, PARENT_IDENTIFIER);

        // 3. 检查合规父块比例
        List<ParentChunk> finalParentChunks;
        finalParentChunks = processParentChunks(initialParentChunks,P_MAX,P_MIN);
//        if (calculateComplianceRatio(initialParentChunks,P_MAX,P_MIN) >= COMPLIANCE_THRESHOLD) {
//            // 合规比例足够，直接处理父块
//            finalParentChunks = processParentChunks(initialParentChunks,P_MAX,P_MIN);
//        } else {
//            // 全文本语义分割
//            finalParentChunks = fullTextSemanticSegmentation(rawText);
//        }

        // 4. 处理子块
        processChildChunks(finalParentChunks,C_MAX,C_MIX,CHILD_IDENTIFIER);

        // 5. 生成向量并存储
//        generateVectorsAndStore(finalParentChunks,P_OVERLAP_SIZE);

//        System.out.println("处理完成! 共生成 " + finalParentChunks.size() + " 个父块");
        return finalParentChunks;
    }
    @KLServiceDefinition(code = "chunk", name = "模式选择", description = "选择通用还是父子模式")
    @KLServiceResult(code = "result", name = "模式选择", description = "择通用还是父子模式", dataType = "STRING")
    public List<?> chooseMode(
            @KLServiceParameter(code = "file", name = "文件", description = "上传文件的字节流", dataType = "FILE", extraInfos = {"isRequired:true"}) @RequestBody(required = true) String rawText,
            @KLServiceParameter(code = "accept", name = "请求方接收类型", description = "请求方可以接受服务方回发的类型，默认：text/plain", dataType = "STRING", extraInfos = {"isRequired:false"}) @RequestHeader(value = "Accept", required = false, defaultValue = MediaType.TEXT_PLAIN_VALUE) String chunkType) throws Exception {
        log.info("开始执行文本提取");
        List<?> resultChunk ;

        if(StrUtil.isEmpty(rawText)){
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

        if (!settingInfo.has("chunkset") || settingInfo.getJSONArray("chunkset").isEmpty()) {
            throw StatusCodeException.error(StatusCode.E_NOT_FOUND, String.format("请先配置分块参数", ThreadLocalUtil.getEntityCode()));
        }
        JSONObject chunkset = settingInfo.getJSONArray("chunkset").getJSONObject(0);
//        int MAX_CHUNK_SIZE = chunkset.getInt("MAX_CHUNK_SIZE");
//        String GENERAL_IDENTIFIER = chunkset.getString("GENERAL_IDENTIFIER");
//        int MIN_CHUNK_SIZE = chunkset.getInt("MIN_CHUNK_SIZE");
//        int OVERLAP_SIZE = chunkset.getInt("OVERLAP_SIZE");
//
//        int P_MIN = chunkset.getInt("P_MIN");
//        int C_MAX = chunkset.getInt("C_MAX");
//        int P_MAX = chunkset.getInt("P_MAX");
//        int C_MIX = chunkset.getInt("C_MIX");
//        String PARENT_IDENTIFIER = chunkset.getString("PARENT_IDENTIFIER");
//        int CHILD_IDENTIFIER = chunkset.getInt("CHILD_IDENTIFIER");
//        int P_OVERLAP_SIZE = chunkset.getInt("P_OVERLAP_SIZE");
        // MAX_CHUNK_SIZE GENERAL_IDENTIFIER MIN_CHUNK_SIZE  P_MIN  P_MAX  OVERLAP_SIZE  C_MAX  PARENT_IDENTIFIER  CHILD_IDENTIFIER  P_OVERLAP_SIZE
//        if(StrUtil.isEmpty(MAX_CHUNK_SIZE) || StrUtil.isEmpty(apiPath) || StrUtil.isEmpty(model) || StrUtil.isEmpty(apiKey)){
//            throw new StatusCodeException(StatusCode.E_INVALID_PARAM, "Incomplete configuration information !");
//        }
        if(chunkType.equals("generalchunk")){
            resultChunk=generalchunks(rawText,chunkset);
        }else{
            resultChunk=parentchildchunk(rawText,chunkset);
        }

        return resultChunk;
    }

    // 通用模式分块配置参数
    private static final int MIN_CHUNK_SIZE = 200;
    private static final int MAX_CHUNK_SIZE = 500;
    private static final double MERGE_THRESHOLD_RATIO = 0.2;
    // 配置参数 - 父子模式
    private static final int P_MIN = 300;   // 父块最小长度
    private static final int P_MAX = 1200;  // 父块最大长度
    private static final int C_MIN = 100;   // 子块最小长度
    private static final int C_MAX = 400;   // 子块最大长度
    private static final double COMPLIANCE_THRESHOLD = 0.7; // 合规父块比例阈值
    private static final int OVERLAP_SIZE = 20; // 重叠区域大小
    public class TextChunk {
        String id;
        String text;
        int start;
        int end;
        List<String> overlapsWith = new ArrayList<>();
        public TextChunk(String text, int start, int end) {
            this.id = java.util.UUID.randomUUID().toString();
            this.text = text;
            this.start = start;
            this.end = end;
        }
    }

    // 段落切割（按双换行符）
    public List<TextChunk> splitParagraphs(String text, String pattern) {
        //"\\n\\s*\\n|。|\\r?\\n"  pattern  为通用模式
        //"\\n\\s*\\n" 为父子模式
        List<TextChunk> chunks = new ArrayList<>();
        String[] paragraphs = text.split(pattern);
        int start = 0;
        for (String para : paragraphs) {
            if (!para.isEmpty()) {
                int end = start + para.length();
                chunks.add(new TextChunk(para, start, end));
                start = end + 1;  // 跳过换行符
            }
        }
        return chunks;
    }

    // 小块合并（贪婪算法）
    public List<TextChunk> mergeSmallChunks(List<TextChunk> chunks, int totalLength,int MAX_CHUNK_SIZE,int MIN_CHUNK_SIZE) {
        List<TextChunk> merged = new ArrayList<>();
        TextChunk current = null;
        int mergeThreshold = (int) (totalLength * MERGE_THRESHOLD_RATIO);

        for (TextChunk chunk : chunks) {
            if (current == null) {
                current = chunk;
                continue;
            }

            // 检查空白距离
            boolean shouldMerge = (chunk.start - current.end) < mergeThreshold &&
                    (current.text.length() + chunk.text.length()) < MAX_CHUNK_SIZE;

            if (chunk.text.length() <= MIN_CHUNK_SIZE && shouldMerge) {
                current = mergeChunks(current, chunk);
            } else {
                merged.add(current);
                current = chunk;
            }
        }
        if (current != null) merged.add(current);
        return merged;
    }
    // 添加重叠元数据
    private void addOverlapMetadata(List<TextChunk> chunks,int OVERLAP_SIZE) {
        for (int i = 0; i < chunks.size() - 1; i++) {
            TextChunk curr = chunks.get(i);
            TextChunk next = chunks.get(i+1);

            // 计算重叠区域（后10%与前10%）
            int overlapSize = Math.min(
//                    Math.max(curr.text.length() / 10, 10),
                    Math.max(curr.text.length() / OVERLAP_SIZE,OVERLAP_SIZE),
                    Math.max(next.text.length() / OVERLAP_SIZE, OVERLAP_SIZE)
            );

            if (overlapSize > 0) {
                String overlapText = curr.text.substring(curr.text.length() - overlapSize) +
                        next.text.substring(0, overlapSize);
                String overlapHash = Integer.toHexString(overlapText.hashCode());
                curr.overlapsWith.add(overlapHash);
                next.overlapsWith.add(overlapHash);
            }
        }
    }

    // 保存结果到文件
    private void saveChunks(List<TextChunk> chunks, String filename) throws IOException {
        List<Map<String, Object>> output = new ArrayList<>();

        for (TextChunk chunk : chunks) {
            Map<String, Object> chunkMap = new LinkedHashMap<>();
            chunkMap.put("id", chunk.id);
            chunkMap.put("text", chunk.text);
            chunkMap.put("start", chunk.start);
            chunkMap.put("end", chunk.end);
//            chunkMap.put("tokens", chunk.tokens);
            chunkMap.put("length", chunk.text.length());
            chunkMap.put("overlaps", chunk.overlapsWith);

            output.add(chunkMap);
        }

        String json = JSON.toJSONString(output, true);
        Files.write(Paths.get(filename), json.getBytes(StandardCharsets.UTF_8));
    }

    // 辅助方法
    public TextChunk mergeChunks(TextChunk c1, TextChunk c2) {
        return new TextChunk(
                c1.text + "。" + c2.text,
                c1.start,
                c2.end
        );
    }

    public String loadText(String path) throws IOException {
        return new String(Files.readAllBytes(Paths.get(path)), StandardCharsets.UTF_8);
    }

    // 按分隔符切分文本
    private List<ParentChunk> splitByDelimiters(String text, String pattern) {
        List<ParentChunk> chunks = new ArrayList<>();
        Pattern regex = Pattern.compile(pattern);
        Matcher matcher = regex.matcher(text);

        int start = 0;
        while (matcher.find()) {
            int end = matcher.start();
            if (end > start) {
                String chunkText = text.substring(start, end).trim();
                if (!chunkText.isEmpty()) {
                    chunks.add(new ParentChunk(chunkText, start, end));
                }
            }
            start = matcher.end();
        }

        // 处理最后一段
        if (start < text.length()) {
            String lastChunk = text.substring(start).trim();
            if (!lastChunk.isEmpty()) {
                chunks.add(new ParentChunk(lastChunk, start, text.length()));
            }
        }
        return chunks;
    }

    private List<ChildChunk> chisplitByDelimiters(String text, String pattern) {
        List<ChildChunk> chunks = new ArrayList<>();
        Pattern regex = Pattern.compile(pattern);
        Matcher matcher = regex.matcher(text);

        int start = 0;
        while (matcher.find()) {
            int end = matcher.start();
            if (end > start) {
                String chunkText = text.substring(start, end).trim();
                if (!chunkText.isEmpty()) {
                    chunks.add(new ChildChunk(chunkText, start, end));
                }
            }
            start = matcher.end();
        }

        // 处理最后一段
        if (start < text.length()) {
            String lastChunk = text.substring(start).trim();
            if (!lastChunk.isEmpty()) {
                chunks.add(new ChildChunk(lastChunk, start, text.length()));
            }
        }
        return chunks;
    }

    // 计算合规父块比例
    private double calculateComplianceRatio(List<ParentChunk> chunks,int P_MAX,int P_MIN) {
        int compliantCount = 0;
        for (ParentChunk chunk : chunks) {
            int length = chunk.text.length();
            if (length > P_MIN && length <= P_MAX) {
                compliantCount++;
            }
        }
        return (double) compliantCount / chunks.size();
    }

    // 全文本语义分割
    private List<ParentChunk> fullTextSemanticSegmentation(String text) {
        // 实际实现应调用语义分割模型
        // 此处简化为按句号分割
        return splitByDelimiters(text, "。");
    }

    // 处理父块长度
    private List<ParentChunk> processParentChunks(List<ParentChunk> chunks,int P_MAX,int P_MIN) {
        List<ParentChunk> result = new ArrayList<>();
        LinkedList<ParentChunk> queue = new LinkedList<>(chunks);

        while (!queue.isEmpty()) {
            ParentChunk current = queue.poll();
            int length = current.text.length();

            if (length > P_MAX) {
                // 语义分割处理
                result.addAll(semanticSplit(current,P_MAX));
            } else if (length <= P_MIN) {
                // 贪婪合并
                ParentChunk merged = greedyMerge(current, queue,P_MAX,P_MIN);
                result.add(merged);
            } else {
                // 合规块
                result.add(current);
            }
        }
        return result;
    }

    // 语义分割处理
    private List<ParentChunk> semanticSplit(ParentChunk chunk,int P_MAX) {
        // 实际实现应调用语义分割模型
        // 此处简化为按句号分割
        List<ParentChunk> chunks = splitByDelimiters(chunk.text, "。");
        List<ParentChunk> result = new ArrayList<>();

        for (ParentChunk subChunk : chunks) {
            if (subChunk.text.length() > P_MAX) {
                // 递归处理仍然过长的块
                result.addAll(semanticSplit(subChunk,P_MAX));
            } else {
                result.add(subChunk);
            }
        }
        return result;
    }

    // 贪婪合并
    private ParentChunk greedyMerge(ParentChunk current, LinkedList<ParentChunk> queue,int P_MAX,int P_MIN) {
        StringBuilder mergedText = new StringBuilder(current.text);
        int end = current.end;

        while (!queue.isEmpty() && mergedText.length() <= P_MIN) {
            ParentChunk next = queue.peek();
            if (next != null) {
                String combined = mergedText + "。" + next.text;
                if (combined.length() <= P_MAX) {
                    mergedText.append("。").append(next.text);
                    end = next.end;
                    queue.poll(); // 移除已合并的块
                } else {
                    break;
                }
            }
        }
        return new ParentChunk(mergedText.toString(), current.start, end);
    }

    // 处理子块
    private void processChildChunks(List<ParentChunk> parentChunks,int C_MAX,int C_MIN,String CHILD_IDENTIFIER) {
        for (ParentChunk parent : parentChunks) {
            // 按句号分割子块
            List<ChildChunk> childChunks = chisplitByDelimiters(parent.text, CHILD_IDENTIFIER);//。

            // 处理子块长度
            List<ChildChunk> finalChildren = new ArrayList<>();
            LinkedList<ChildChunk> queue = new LinkedList<>(childChunks);

            while (!queue.isEmpty()) {
                ChildChunk current = queue.poll();
                int length = current.text.length();

                if (length > C_MAX) {
                    // 语义分割处理
                    finalChildren.addAll(semanticSplitChild(current));
                } else if (length <= C_MIN) {
                    // 贪婪合并
                    ChildChunk merged = greedyMergeChild(current, queue,C_MAX,C_MIN);
                    finalChildren.add(merged);
                } else {
                    // 合规块
                    finalChildren.add(current);
                }
            }

            parent.childChunks = finalChildren;
        }
    }

    // 语义分割子块
    private List<ChildChunk> semanticSplitChild(ChildChunk chunk) {
        // 实际实现应调用语义分割模型
        // 此处简化为按逗号分割
        List<ChildChunk> result = new ArrayList<>();
        String[] parts = chunk.text.split("，");
        int start = 0;

        for (String part : parts) {
            if (!part.trim().isEmpty()) {
                int end = start + part.length();
                result.add(new ChildChunk(part.trim(), start, end));
                start = end + 1; // 跳过逗号
            }
        }
        return result;
    }

    // 贪婪合并子块
    private ChildChunk greedyMergeChild(ChildChunk current, LinkedList<ChildChunk> queue,int C_MAX,int C_MIN) {
        StringBuilder mergedText = new StringBuilder(current.text);
        int end = current.end;

        while (!queue.isEmpty() && mergedText.length() <= C_MIN) {
            ChildChunk next = queue.peek();
            if (next != null) {
                String combined = mergedText + "。" + next.text;
                if (combined.length() <= C_MAX) {
                    mergedText.append("。").append(next.text);
                    end = next.end;
                    queue.poll(); // 移除已合并的块
                } else {
                    break;
                }
            }
        }
        return new ChildChunk(mergedText.toString(), current.start, end);
    }

    // 生成向量并存储
    private void generateVectorsAndStore(List<ParentChunk> chunks,int OVERLAP_SIZE) throws Exception {
        for (ParentChunk parent : chunks) {
            // 计算父块重叠哈希
            parent.overlapHash = calculateOverlapHash(parent.text,OVERLAP_SIZE);

            // 处理子块
//            for (ChildChunk child : parent.childChunks) {
//                // 生成子块向量（实际实现应调用向量化模型）
//                child.vector = "VECTOR_" + child.text.hashCode();
//            }
        }

        // 存储结果
        saveToJson(chunks, "parentchild_chunks.json");
    }

    // 计算重叠哈希
    private String calculateOverlapHash(String text,int OVERLAP_SIZE) {
//        double aa=text.length() * OVERLAP_SIZE * 0.01;
        int overlap = Math.min((int)(text.length() * OVERLAP_SIZE * 0.01), text.length() / 4);
        String start = text.substring(0, Math.min(overlap, text.length()));
        String end = text.substring(Math.max(0, text.length() - overlap));
        return (start + end).hashCode() + "";
    }

    // 保存为JSON
    private void saveToJson(List<ParentChunk> chunks, String path) throws Exception {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        String json = gson.toJson(chunks);
        Files.write(Paths.get(path), json.getBytes());
    }

    // 父块数据结构
    public class ParentChunk {
        String id;
        String text;
        int start;
        int end;
        String overlapHash;
        List<ChildChunk> childChunks = new ArrayList<>();

        public ParentChunk(String text, int start, int end) {
            this.id = UUID.randomUUID().toString();
            this.text = text;
            this.start = start;
            this.end = end;
        }
    }

    // 子块数据结构
    public class ChildChunk {
        String id;
        String parentId;
        String text;
        int start;
        int end;
//        String vector;

        public ChildChunk(String text, int start, int end) {
            this.id = UUID.randomUUID().toString();
            this.text = text;
            this.start = start;
            this.end = end;
        }
    }

}
