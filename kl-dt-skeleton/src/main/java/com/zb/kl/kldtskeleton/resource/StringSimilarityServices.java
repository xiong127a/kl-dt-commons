package com.zb.kl.kldtskeleton.resource;

import com.google.common.collect.Lists;
import com.zb.kl.kldtmetadata.metadata.DataSchemaDefinition;
import com.zb.kl.kldtmetadata.metadata.FieldDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLResources;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceParameter;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceResult;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.kldtmetadata.types.basictypes.BasicArray;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtskeleton.skeleton.ResourceModel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.text.similarity.CosineSimilarity;
import org.apache.commons.text.similarity.JaccardSimilarity;
import org.apache.commons.text.similarity.LevenshteinDistance;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Author: wyt
 * @CreateTime: 2025-04-09  10:59
 * @Description: 计算两个字符的相似度
 */

@Slf4j
@Getter
@Setter
@FieldDefaults(level = lombok.AccessLevel.PRIVATE)
@KLResources(name = "StringSimilarityServices", description = "字符串相似性分析")
public class StringSimilarityServices extends ResourceModel {


    /**
     * 用于计算两个字符串之间的最小编辑操作次数（插入、删除、替换）来转换一个字符串为另一个字符串。编辑距离越小，表示两个字符串越相似
     */
    @KLServiceDefinition(code = "levenshteinSimilarity", name = "Levenshtein相似度", description = "Levenshtein两个字符串相似度")
    @KLServiceResult(code = "result", name = "相似度", description = "相似度 例如：0.7142857142857143", dataType = "Double")
    public double levenshteinSimilarity(
            @KLServiceParameter(code = "left", name = "对比字符串", description = "对比字符串", dataType = "STRING") String left,
            @KLServiceParameter(code = "right", name = "对比字符串", description = "对比字符串", dataType = "STRING") String right){
        int distance = LevenshteinDistance.getDefaultInstance().apply(left, right);
        return  1 - (double) distance / Math.max(left.length(), right.length());
    }
    @KLServiceDefinition(code = "levenshteinSimilarityArray", name = "Levenshtein数组相似度", description = "Levenshtein一个字符串与一组字符串比较")
    @KLServiceResult(code = "result", name = "相似度", description = "相似度", dataType = "DataSet")
    public DataSet levenshteinSimilarityArray(
            @KLServiceParameter(code = "left", name = "对比字符串", description = "对比字符串", dataType = "STRING") String left,
            @KLServiceParameter(code = "arrayRight", name = "字符串集合", description = "字符串集合", dataType = "String_Array") List<String> arrayRight){
        List<Double> similarityList = arrayRight.stream().map(right -> levenshteinSimilarity(left, right)).toList();
        return similarityDataSet(similarityList);
    }

    /**
     * 用于计算两个集合之间的相似度，可以将字符串视为字符的集合，计算它们的交集和并集的比值。Jaccard相似度的取值范围是0到1，值越接近1表示相似度越高
     */
    @KLServiceDefinition(code = "jaccardSimilarity", name = "Jaccard相似度", description = "Jaccard两个字符串相似度")
    @KLServiceResult(code = "result", name = "相似度", description = "相似度 例如：0.63", dataType = "Double")
    public double jaccardSimilarity(
            @KLServiceParameter(code = "left", name = "对比字符串", description = "对比字符串", dataType = "STRING") String left,
            @KLServiceParameter(code = "right", name = "对比字符串", description = "对比字符串", dataType = "STRING") String right){
        JaccardSimilarity jaccardSimilarity = new JaccardSimilarity();
        return jaccardSimilarity.apply(left, right);
    }

    @KLServiceDefinition(code = "jaccardSimilarityArray", name = "Jaccard数组相似度", description = "Jaccard一个字符串与一组字符串比较")
    @KLServiceResult(code = "result", name = "相似度", description = "相似度", dataType = "DataSet")
    public DataSet jaccardSimilarityArray(
            @KLServiceParameter(code = "left", name = "对比字符串", description = "对比字符串", dataType = "STRING") String left,
            @KLServiceParameter(code = "arrayRight", name = "字符串集合", description = "字符串集合", dataType = "String_Array") List<String> arrayRight){
        List<Double> similarityList = arrayRight.stream().map(right -> jaccardSimilarity(left, right)).toList();
        return similarityDataSet(similarityList);
    }

    /**
     * Cosine相似度：常用于计算文本相似度，将字符串视为向量，计算它们的夹角余弦值。Cosine相似度的取值范围也是0到1，值越接近1表示相似度越高
     */
    @KLServiceDefinition(code = "cosineSimilarity", name = "Cosine相似度", description = "Cosine两个字符串相似度")
    @KLServiceResult(code = "result", name = "相似度", description = "相似度 例如：0.629940788348712", dataType = "Double")
    public double cosineSimilarity(
            @KLServiceParameter(code = "left", name = "对比字符串", description = "对比字符串", dataType = "STRING") String left,
            @KLServiceParameter(code = "right", name = "对比字符串", description = "对比字符串", dataType = "STRING") String right){
        Map<CharSequence, Integer> leftVector = Arrays.stream(left.split("")).collect(Collectors.toMap(c -> c, c -> 1, Integer::sum));
        Map<CharSequence, Integer> rightVector = Arrays.stream(right.split("")).collect(Collectors.toMap(c -> c, c -> 1, Integer::sum));
        CosineSimilarity cosineSimilarity = new CosineSimilarity();
        return cosineSimilarity.cosineSimilarity(leftVector, rightVector);
    }

    @KLServiceDefinition(code = "cosineSimilarityArray", name = "Cosine数组相似度", description = "Cosine一个字符串与一组字符串比较")
    @KLServiceResult(code = "result", name = "相似度", description = "相似度", dataType = "DataSet")
    public DataSet cosineSimilarityArray(
            @KLServiceParameter(code = "left", name = "对比字符串", description = "对比字符串", dataType = "STRING") String left,
            @KLServiceParameter(code = "arrayRight", name = "字符串集合", description = "字符串集合", dataType = "String_Array") List<String> arrayRight){
        List<Double> similarityList = arrayRight.stream().map(right -> cosineSimilarity(left, right)).toList();
        return similarityDataSet(similarityList);
    }

    public DataSet similarityDataSet(List<Double> similarityList){
        KVCollection kvCollection = new KVCollection();
        kvCollection.put("similarity", new BasicArray(similarityList, DataType.DOUBLE_ARRAY));
        DataSet dataSet = new DataSet(new DataSchemaDefinition(Lists.newArrayList(new FieldDefinition("similarity", "similarity", DataType.DOUBLE_ARRAY))));
        dataSet.addRow(kvCollection);
        return dataSet;
    }

    public static void main(String[] args) {
        StringSimilarityServices services = new StringSimilarityServices();
        String str1 = "abcqwfq";
        String str2 = "abcdwfg";
        List<String> arrayStr = Lists.newArrayList("abcqffq", "abcqwfq", "abcdwfg1", "abcdwfg", "abcdwfg3");
        System.out.println(services.levenshteinSimilarity(str1, str2));
        System.out.println(services.levenshteinSimilarityArray(str1, arrayStr));

        System.out.println(services.jaccardSimilarity(str1, str2));
        System.out.println(services.jaccardSimilarityArray(str1, arrayStr));

        System.out.println(services.cosineSimilarity(str1, str2));
        System.out.println(services.cosineSimilarityArray(str1, arrayStr));
    }
}
