package com.zb.kl.kldtmetadata.types;

import java.util.ArrayList;
import java.util.List;

/**
 * 分类
 *
 * @author qianyue
 * @since 2025-07-16
 */
public class CategoryType {

    public final static String UNKNOWN = "未分类";
    public final static String META = "元模型";
    public final static String CONFIG = "配置管理";
    public final static String ENTITY = "实体管理";
    public final static String ASPECT = "数据模型属性";
    public final static String TABLE = "数据表属性";
    public final static String RELATION = "关系管理";
    public final static String EVENT = "事件管理";
    public final static String MCP = "MCP";
    public final static String AGENT = "智能体";

    public final static String KNOWLEDGEBASE = "知识库";
    public final static String KNOWLEDGEGRAPH = "知识图谱";

    public final static List<String> ALL = new ArrayList<>();

    static {
        ALL.add(UNKNOWN);
        ALL.add(META);
        ALL.add(CONFIG);
        ALL.add(ENTITY);
        ALL.add(ASPECT);
        ALL.add(TABLE);
        ALL.add(RELATION);
        ALL.add(EVENT);
        ALL.add(MCP);
        ALL.add(AGENT);
        ALL.add(KNOWLEDGEBASE);
        ALL.add(KNOWLEDGEGRAPH);
    }
}
