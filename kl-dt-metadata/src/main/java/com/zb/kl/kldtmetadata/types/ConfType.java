package com.zb.kl.kldtmetadata.types;

/**
 * 配置类型
 *
 * @author qianyue
 * @since 2025-09-02
 */
public enum ConfType {

    /**
     * 通用
     */
    GENERAL,

    /**
     * 提示词
     */
    PROMPT,

    /**
     * 工具
     */
    TOOLS,

    /**
     * ReAct配置
     */
    REACT,

    /**
     * 大模型
     */
    LLM,

    /**
     * MCP
     */
    MCP,

    /**
     * 知识库
     */
    KNOWLEDGE_BASE,

    /**
     * 短记忆
     */
    MEMORY_SHORT,

    /**
     * 长记忆
     */
    MEMORY_LONG,

    /**
     * 内容审核
     */
    REVIEW;

}
