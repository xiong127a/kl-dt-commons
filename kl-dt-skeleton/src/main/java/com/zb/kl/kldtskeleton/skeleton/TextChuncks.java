package com.zb.kl.kldtskeleton.skeleton;

import cn.hutool.core.util.StrUtil;
import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntityConfig;
import com.zb.kl.kldtmetadata.metadata.DataSchemaDefinition;
import com.zb.kl.kldtmetadata.metadata.FieldDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.*;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtskeleton.entity.LocalStoreInfo;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import lombok.AccessLevel;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.web.bind.annotation.RequestBody;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.zb.kl.kldtskeleton.skeleton.DigitalTwin.entityConfigMapper;

/**
 * .
 *
 * @author wangyuzhu
 * @since 2025-08-26
 */
@Slf4j
@KLDigitalTwin(code = "TextChuncks", name = "文本分块", description = "对文件内容进行分块",disable = true)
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

//public class TextChuncks extends DigitalTwin {
public class TextChuncks {

    @KLServiceDefinition(code = "generalchunks", name = "通用模式分块", description = "通用模式分块")
    @KLServiceResult(code = "result", name = "执行结果", description = "文本内容", dataType = "json")
    public static DataSet generalchunks(
            @KLServiceParameter(code = "String", name = "文本", description = "源数据解析后的文本", dataType = "String", extraInfos = {"isRequired:true"}) @RequestBody(required = true) String rawText,
            @KLServiceParameter(code = "JSONObject", name = "文本", description = "源数据解析后的文本", dataType = "String", extraInfos = {"isRequired:true"}) @RequestBody(required = true) JSONObject chunkset) throws Exception {
        log.info("开始执行文本提取");
        int MAX_CHUNK_SIZE = chunkset.getInt("MAX_CHUNK_SIZE");
        String GENERAL_IDENTIFIER = chunkset.getString("GENERAL_IDENTIFIER");
//        int MIN_CHUNK_SIZE = chunkset.getInt("MIN_CHUNK_SIZE");
        int OVERLAP_SIZE = chunkset.getInt("OVERLAP_SIZE");
        // 1. 分割符\n\s*\n|。|\r?\n切割
        DataSet chunks = splitParagraphs(rawText,GENERAL_IDENTIFIER);
        // 2. 小块合并
        DataSet finalChunks = mergeSmallChunks(chunks, MAX_CHUNK_SIZE,GENERAL_IDENTIFIER);
        // 3. 生成块元数据
        addOverlapMetadata(finalChunks,OVERLAP_SIZE);

        return finalChunks;
    }

    @KLServiceDefinition(code = "parentchildchunk", name = "父子模式分块", description = "父子模式分块")
    @KLServiceResult(code = "result", name = "执行结果", description = "文本内容", dataType = "STRING")
    public static DataSet parentchildchunk(
            @KLServiceParameter(code = "String", name = "文本", description = "源数据解析后的文本", dataType = "String", extraInfos = {"isRequired:true"}) @RequestBody(required = true) String rawText,
            @KLServiceParameter(code = "JSONObject", name = "文本", description = "源数据解析后的文本", dataType = "String", extraInfos = {"isRequired:true"}) @RequestBody(required = true) JSONObject chunkset) throws Exception {
        log.info("开始执行文  本提取");
//        int P_MIN = chunkset.getInt("P_MIN");
        int C_MAX = chunkset.getInt("C_MAX");
        int P_MAX = chunkset.getInt("P_MAX");
//        int C_MIX = chunkset.getInt("C_MIX");
        String PARENT_IDENTIFIER = chunkset.getString("PARENT_IDENTIFIER");
        String CHILD_IDENTIFIER = chunkset.getString("CHILD_IDENTIFIER");
        int P_OVERLAP_SIZE = chunkset.getInt("P_OVERLAP_SIZE");
        // 2. 按分隔符切分 "\\n\\s*\\n"
        DataSet initialParentChunks = splitByDelimiters(rawText, PARENT_IDENTIFIER);
        // 3.
        DataSet finalParentChunks= processParentChunks(initialParentChunks,P_MAX,PARENT_IDENTIFIER);
        addOverlapMetadata(finalParentChunks,P_OVERLAP_SIZE);
        // 4. 处理子块
        processChildChunks(finalParentChunks,C_MAX,CHILD_IDENTIFIER);
        return finalParentChunks;
    }

    @KLServiceDefinition(code = "chunk", name = "模式选择", description = "选择通用还是父子模式")
    @KLServiceResult(code = "result", name = "模式选择", description = "择通用还是父子模式", dataType = "STRING")
    public DataSet chooseMode(
            @KLServiceParameter(code = "file", name = "文件", description = "上传文件的字节流", dataType = "FILE", extraInfos = {"isRequired:true"}) @RequestBody(required = true) String rawText,
            @KLServiceParameter(code = "JSONObject", name = "文本", description = "源数据解析后的文本", dataType = "String", extraInfos = {"isRequired:true"}) @RequestBody(required = true) JSONObject chunkset,
            @KLServiceParameter(code = "accept", name = "请求方接收类型", description = "请求方可以接受服务方回发的类型，默认：text/plain", dataType = "STRING", extraInfos = {"isRequired:false"}) @RequestBody(required = true) String chunkType) throws Exception {
        log.info("开始执行文本提取");
        DataSet resultChunk ;

//        if(StrUtil.isEmpty(rawText)){
//            throw new StatusCodeException(StatusCode.E_INVALID_PARAM, "text is null");
//        }
//        LocalStoreInfo storeInfo = ThreadLocalUtil.getLocalStoreInfo();
//        if (storeInfo == null) {
//            throw new StatusCodeException(StatusCode.E_LACK_PARAMS, "LocalStoreInfo is null");
//        }
//        DigitalTwinEntityConfig configuration = entityConfigMapper.getByEntityCode(storeInfo.getEntityCode());
//        if (configuration == null || StringUtils.isBlank(configuration.getConfigInfo())) {
//            throw new StatusCodeException(StatusCode.E_INVALID_PARAM, "Configuration is null");
//        }
//        JSONObject settingInfo = new JSONObject(configuration.getConfigInfo());
//
//        if (!settingInfo.has("chunkset") || settingInfo.getJSONArray("chunkset").isEmpty()) {
//            throw StatusCodeException.error(StatusCode.E_NOT_FOUND, String.format("请先配置分块参数", ThreadLocalUtil.getEntityCode()));
//        }
//        JSONObject chunkset = settingInfo.getJSONArray("chunkset").getJSONObject(0);

        if(chunkType.equals("generalChunk")){
            resultChunk=generalchunks(rawText,chunkset);
        }else{
            resultChunk=parentchildchunk(rawText,chunkset);
        }

        return resultChunk;
    }

    public static JSONObject cTextChunk(String text, int start, int end) {
        JSONObject object = new JSONObject();
        object.put("id", UUID.randomUUID().toString());
        object.put("text", text);
        object.put("start", start);
        object.put("end", end);

        object.put("overlapHash", new ArrayList<String>()); // 初始为null
        return object;
    }

    // 段落切割（按双换行符）
    public static DataSet splitParagraphs(String text, String pattern) throws Exception {
        //"\\n\\s*\\n|。|\\r?\\n"  pattern  为通用模式
        //"\\n\\s*\\n" 为父子模式
        DataSet chunks = cre_dataset();
        String[] paragraphs = text.split(pattern);
        int start = 0;
        for (String para : paragraphs) {
            if (!para.isEmpty()) {
                int end = start + para.length();
                chunks.addRow(chunkToJson(para,start,end));
                start = end + 1;  // 跳过换行符
            }
        }
        return chunks;
    }
    public static JSONObject chunkToJson(String para,int start,int end){
        JSONObject chunk= cTextChunk(para,start,end);
        JSONObject o =new JSONObject();
        o.put("json",chunk);
        return o;
    }

    // 小块合并（贪婪算法）
    public static DataSet mergeSmallChunks(DataSet chunks,int MAX_CHUNK_SIZE,String GENERAL_IDENTIFIER) throws Exception {
        DataSet merged = cre_dataset();
        JSONObject current = null;
        for (KVCollection ochunk : chunks.getData()) {
            JSONObject chunk = (JSONObject) ochunk.getValue("json");
            if (current == null) {
                current = chunk;
                continue;
            }

            // 检查空白距离
//            boolean shouldMerge = (chunk.start - current.end) < mergeThreshold &&
//                    (current.text.length() + chunk.text.length()) < MAX_CHUNK_SIZE;

            if (chunk.getString("text").length()+current.getString("text").length() <= MAX_CHUNK_SIZE) {
//                TextChunk tc=new TextChunk();
                current = cTextChunk(current.getString("text")+GENERAL_IDENTIFIER+chunk.getString("text"),current.getInt("start"),chunk.getInt("end"));
            } else {
//                JSONObject o =new JSONObject();
//                o.put("textchunks",current);
                merged.addRow(chunkToJson(current.getString("text"),current.getInt("start"),current.getInt("end")));
                current = chunk;
            }
        }
        if (current != null) merged.addRow(chunkToJson(current.getString("text"),current.getInt("start"),current.getInt("end")));
        return merged;
    }
    // 添加重叠元数据
    private static void addOverlapMetadata(DataSet chunks,int OVERLAP_SIZE) throws Exception {
//        DataSet resultChunks = cre_dataset();
        JSONObject tmp=null;
        for (int i = 0; i < chunks.rowCount() - 1; i++) {

            JSONObject curr = (JSONObject) chunks.getRow(i).getValue("json");
            if (tmp!=null) curr=tmp;
            JSONObject next = (JSONObject) chunks.getRow(i+1).getValue("json");

            int overlapSize = Math.min(
                    curr.getString("text").length() * OVERLAP_SIZE / 100,
                    next.getString("text").length() * OVERLAP_SIZE / 100
            );

            if (overlapSize > 0) {
                String overlapText = curr.getString("text").substring(curr.getString("text").length() - overlapSize) +
                        next.getString("text").substring(0, overlapSize);
                String overlapHash = Integer.toHexString(overlapText.hashCode());
                JSONArray listcurr = (JSONArray) curr.get("overlapHash");
                ArrayList<String> curra = new ArrayList<String>();
                for(int ii=0;ii<listcurr.length();ii++){ curra.add(listcurr.getString(ii));}
                curra.add(overlapHash);
                curr.put("overlapHash",curra);
                ArrayList<String> nexta = new ArrayList<>();
                nexta.add(overlapHash);
                next.put("overlapHash",nexta);
                JSONObject o=new JSONObject();
                o.put("json",curr);
//                resultChunks.addRow(o);//chunkToJson(curr.getString("text"),curr.getInt("start"), curr.getInt("end")));
                tmp = next;
//                if (i+1==chunks.rowCount()-1) resultChunks.addRow(chunkToJson(next.getString("text"),next.getInt("start"), next.getInt("end")));
            }
        }
//        return resultChunks;
    }


    public static String loadText(String path) throws IOException {
        return new String(Files.readAllBytes(Paths.get(path)), StandardCharsets.UTF_8);
    }
    public static JSONObject chunkToJson_p(String chunkText,int start,int end){
        JSONObject o =new JSONObject();
        o.put("json",cParentChunk(chunkText, start, end));
        return o;
    }

    public static DataSet cre_dataset(){
        DataSet chunks = new DataSet();
        List<FieldDefinition> fields = new ArrayList<>();
        fields.add(new FieldDefinition("json", DataType.JSON.name()));
        fields.add(new FieldDefinition("json",DataType.DATASET.name()));
        DataSchemaDefinition D = new DataSchemaDefinition(fields);
        chunks.setSchema(D);
        return chunks;
    }
    // 按分隔符切分文本
    private static DataSet splitByDelimiters(String text, String pattern) throws Exception {
        DataSet chunks = cre_dataset();
        Pattern regex = Pattern.compile(pattern);
        Matcher matcher = regex.matcher(text);

        int start = 0;
        while (matcher.find()) {
            int end = matcher.start();
            if (end > start) {
                String chunkText = text.substring(start, end).trim();
                if (!chunkText.isEmpty()) {
                    chunks.addRow(chunkToJson_p(chunkText, start, end));
                }
            }
            start = matcher.end();
        }

        // 处理最后一段
        if (start < text.length()) {
            String lastChunk = text.substring(start).trim();
            if (!lastChunk.isEmpty()) {
                chunks.addRow(chunkToJson_p(lastChunk, start, text.length()));
            }
        }
        return chunks;
    }
    private static List<JSONObject> chisplitByDelimiters(String text, String pattern) throws Exception {
        List<JSONObject> chunks = new ArrayList<>();
        Pattern regex = Pattern.compile(pattern);
        Matcher matcher = regex.matcher(text);

        int start = 0;
        while (matcher.find()) {
            int end = matcher.start();
            if (end > start) {
                String chunkText = text.substring(start, end).trim();
                if (!chunkText.isEmpty()) {
//                    chunks.add(chunkToJson_c(chunkText, start, end));
                    chunks.add(cChildChunk(chunkText, start, end));
                }
            }
            start = matcher.end();
        }

        // 处理最后一段
        if (start < text.length()) {
            String lastChunk = text.substring(start).trim();
            if (!lastChunk.isEmpty()) {
//                chunks.add(chunkToJson_c(lastChunk, start, text.length()));
                chunks.add(cChildChunk(lastChunk, start, text.length()));
            }
        }
        return chunks;
    }

    // 计算合规父块比例
//    private double calculateComplianceRatio(List<ParentChunk> chunks,int P_MAX,int P_MIN) {
//        int compliantCount = 0;
//        for (ParentChunk chunk : chunks) {
//            int length = chunk.text.length();
//            if (length > P_MIN && length <= P_MAX) {
//                compliantCount++;
//            }
//        }
//        return (double) compliantCount / chunks.size();
//    }

    // 全文本语义分割
    private DataSet fullTextSemanticSegmentation(String text) throws Exception {
        // 实际实现应调用语义分割模型
        // 此处简化为按句号分割
        return splitByDelimiters(text, "。");
    }

    // 处理父块长度
    private static DataSet processParentChunks(DataSet chunks,int P_MAX,String PARENT_IDENTIFIER) throws Exception {
        DataSet merged = cre_dataset();
        JSONObject current = null;

        for (KVCollection ochunk : chunks.getData()) {
            JSONObject chunk = (JSONObject) ochunk.getValue("json");
            if (current == null) {
                current = chunk;
                continue;
            }
            if (chunk.getString("text").length()+current.getString("text").length() <= P_MAX) {
                current =cParentChunk(current.getString("text")+PARENT_IDENTIFIER+chunk.getString("text"),current.getInt("start"),chunk.getInt("end"));
            } else {
                merged.addRow(chunkToJson_p(current.getString("text"),current.getInt("start"),current.getInt("end")));
                current = chunk;
            }
        }
        if (current != null) merged.addRow(chunkToJson_p(current.getString("text"),current.getInt("start"),current.getInt("end")));

        return merged;
    }

    // 语义分割处理
//    private DataSet semanticSplit(ParentChunk chunk,int P_MAX) throws Exception {
//        // 实际实现应调用语义分割模型
//        // 此处简化为按句号分割
//        DataSet chunks = splitByDelimiters(chunk.text, "。");
//        DataSet result = new DataSet();
//
//        for (KVCollection subChunk_ : chunks.getData()) {
//            ParentChunk subChunk = (ParentChunk) subChunk_.getValue("textchunks");
////            if (subChunk.text.length() > P_MAX) {
////                // 递归处理仍然过长的块
////                result.addAll(semanticSplit(subChunk,P_MAX));
////
////            } else {
//                result.addRow(chunkToJson_p(subChunk));
////            }
//        }
//        return result;
//    }



    // 处理子块
    private static void processChildChunks(DataSet parentChunks,int C_MAX,String CHILD_IDENTIFIER) throws Exception {
//        DataSet resultDataSet = cre_dataset();
        for (KVCollection oparent : parentChunks.getData()) {
            JSONObject parent = (JSONObject) oparent.getValue("json");
            String raw = parent.getString("text");
            // 按句号分割子块
            List<JSONObject> childChunks = chisplitByDelimiters(raw, CHILD_IDENTIFIER);//。

            // 处理子块长度
            List<JSONObject> finalChildren = new ArrayList<>();

            JSONObject current = null;

            for (JSONObject chunk : childChunks) {
                if (current == null) {
                    current = chunk;
                    continue;
                }
                if (chunk.getString("text").length()+current.getString("text").length() <= C_MAX) {
                    current = cChildChunk(current.getString("text")+CHILD_IDENTIFIER+chunk.getString("text"),current.getInt("start"),chunk.getInt("end"));
                } else {
                    finalChildren.add(current);
                    current = chunk;
                }
            }
            if (current != null) finalChildren.add(current);

            parent.put("childChunks",finalChildren);
        }
    }

    public static JSONObject cParentChunk(String text, int start, int end) {
        JSONObject object = new JSONObject();
        object.put("id",UUID.randomUUID().toString());
        object.put("text",text);
        object.put("start",start);
        object.put("end",end);
        object.put("overlapHash", new ArrayList<String>()); // 初始为null
        object.put("childChunks", new JSONArray()); // 空的子块数组
        return object;
    }
    public static JSONObject cChildChunk(String text, int start, int end) {
        JSONObject object = new JSONObject();
        object.put("id",UUID.randomUUID().toString());
        object.put("text",text);
        object.put("start",start);
        object.put("end",end);
        return object;
    }

    public static void main(String[] args) throws Exception {
        String t = loadText("D:/work/knowledge_base_system/src/main/java/org/example/knowledgebase/chunker/t.txt");
        JSONObject cset = new JSONObject();
        cset.put("C_MAX",200);
        cset.put("PARENT_IDENTIFIER","\\n\\s*\\n");
        cset.put("P_OVERLAP_SIZE",15);
        cset.put("P_MAX",600);
        cset.put("CHILD_IDENTIFIER","。");
        DataSet tt  = parentchildchunk(t,cset);
        cset.put("MAX_CHUNK_SIZE",500);
        cset.put("GENERAL_IDENTIFIER","\\n\\s*\\n");
        cset.put("OVERLAP_SIZE",15);
        DataSet ttt = generalchunks(t,cset);
        System.out.println("...");
    }
}
