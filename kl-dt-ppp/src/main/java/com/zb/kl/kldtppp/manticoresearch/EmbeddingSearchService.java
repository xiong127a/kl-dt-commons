package com.zb.kl.kldtppp.manticoresearch;

import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.zb.kl.kldtppp.entity.dto.*;

import java.util.*;

/**
 * @Author: wyt
 * @CreateTime: 2025-08-11  10:11
 * @Description: 向量数据库操作
 */
public interface EmbeddingSearchService {

    /**
     * 执行SQL
     * @param body 例：select * from tableName
     * @param rawResponse true
     */
    Object exeSql(String body, Boolean rawResponse);

    /**
     * 创建表
     * float_vector：定义了一个浮点数向量类型的字段。这种类型用于存储数值向量数据
     * knn_type：HNSW 是一种先进的图基近邻搜索算法，能够在大规模数据集中实现快速且准确的最近邻查找。
     * knn_dims：表示该向量的维度为 128 或 256。这意味着每个向量将包含 128 个浮点数元素
     * hnsw_similarity：L2 距离是一种常用的度量方式，用来衡量两个向量之间的差异大小。在这种情况下，较小的距离表示更高的相似度
     * charset_table = 'english,cjk,0..9'：表示在索引时，将保留英文、中文、日文、韩文字符以及数字，而其他字符则可能被视为分隔符或被忽略
     * morphology = 'stem_en,icu_chinese'：在处理英文内容时应用词干提取，在处理中文内容时使用 ICU 提供的中文特定处理方法。
     * @param columns 列定义
     */
    Object create(List<ColumnDefinition> columns);

    /**
     * 添加列
     * 向量字段类型： float_vector
     * @param c 列定义
     */
    Object addColumn(ColumnDefinition c);

    /**
     * 删除列
     * @param tableName 表名
     * @param columnName 列名
     */
    Object deleteColumn(String tableName, String columnName);

    /**
     * 插入数据
     * @param tableData 表数据
     */
    Object insert(TableData tableData);

    /**
     * 更新数据
     * @param updateData 更新数据
     */
    Object update(UpdateTableData updateData);

    /**
     * 删除数据
     * @param tableName 表名
     * @param queryConditions 查询条件
     */
    Object delete(String tableName, Map<String, Object> queryConditions);

    /**
     * 删除表
     * @param tableName 表名
     */
    Object deleteTable(String tableName);

    /**
     * 搜索数据
     * @param limit 查询数量
     * @param queryParam 查询参数
     * @param vectorField 向量字段
     * @param tableName 表名
     */
    Object search(int limit, String queryParam, String vectorField, String tableName);

    /**
     * 精确搜索数据
     * @param queryConditions 查询条件
     * @param tableName 表名
     * @param offset 当前页码
     * @param limit 查询数量
     */
    Object preciseSearch(Map<String, Object> queryConditions, String tableName, Integer offset, Integer limit);

    /**
     * 组合查询
     * @param limit 查询数量
     * @param queryParam 搜索参数
     * @param vectorField 向量字段
     * @param tableName 表名
     * @param queryConditions 查询条件
     */
    Object compoundQuery(int limit, String queryParam, String vectorField, String tableName, Map<String, Object> queryConditions);

    Object fullSearch(int limit, String queryParam, String vectorField, String tableName, List<String> fileCodeList);
    /**
     * 获取向量参数
     * @return 向量参数
     */
    EmbeddingParam getEmbeddingParam();

    RerankerParam getRerankerParam();

    default String getReranker(String query, List<String> list){
        try {
            RerankerParam p = getRerankerParam();
            String url = p.getApiUrl()+p.getApiPath();
            Map<String,  Object> param = Map.of("model", p.getModel(), "query", query, "documents", list);
            HttpRequest request = HttpRequest.post(url)
                    .header("Content-Type", "application/json").header("Authorization", p.getApiKey())
                    .body(JSONUtil.toJsonStr( param));
            return request.execute().body();
        } catch (Exception e) {
            return "调用重排模型失败失败,请检查模型是否正常运行：" + e.toString();
        }
    }

    /**
     * 文本向量
     * @param message 请求参数
     * @return 向量数组
     */
    default JSONArray getTextEmbedding(String message){
        EmbeddingParam embeddingParam = getEmbeddingParam();
        String url = embeddingParam.getBaseUrl() + embeddingParam.getApiPath();
        // 字符向量化
        Map<String,  Object> param = Map.of("model", embeddingParam.getModel(), "input", message);
        HttpRequest request = HttpRequest.post(url)
                .header("Content-Type", "application/json").header("Authorization", embeddingParam.getApiKey())
                .body(JSONUtil.toJsonStr( param));
        try (cn.hutool.http.HttpResponse response = request.execute()) {
            String result = response.body();
            JSONObject json = JSONUtil.parseObj(result);
            JSONObject embeddingJson = json.getJSONArray("data").getJSONObject(0);
            return embeddingJson.getJSONArray("embedding");
        }
    }


    /**
     * 格式化SQL条件的辅助方法
     * @param key 字段
     * @param value 值
     */
    default String formatCondition(String key, Object value){
        if (value == null) {
            return key + " IS NULL";
        } else if (value instanceof String || value instanceof Date) {
            return key + " = '" + value + "'";
        } else {
            return key + " = " + value;
        }
    }
}
