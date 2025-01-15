package com.zb.kl.kldtmetadata.types;

/**
 * 数字模型种类
 * 通用模型（时空模型、几何模型、地理模型、气象模型、AI模型、LLM模型）、数据表模型、数据模型
 *
 * @author qianyue
 * @since 2025-01-06
 */
public enum AspectType {

    GENERAL("general", "通用模型"),
    SPACETIME("spacetime", "时空模型"),
    GEOMETRY("geometry", "几何模型"),
    GEOGRAPHY("geography", "地理模型"),
    ATMOSPHERE("atmosphere", "气象模型"),
    AI("ai", "AI模型"),
    LLM("llm", "LLM模型"),
    DATA_TABLE("dataTable", "数据表"),
    DATA_SCHEMA("dataSchema", "数据模型");

    private final String code;
    private final String name;

    AspectType(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    /**
     * 是否存在已有模型种类
     * @param key code或name
     * @return 是或否
     */
    public static boolean exist(String key) {
        for (AspectType type : AspectType.values()) {
            if (type.name.equalsIgnoreCase(key)) {
                return true;
            } else if (type.code.equalsIgnoreCase(key)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 根据code或name获取模型种类的code，若不存在返回null
     * @param key code或name
     * @return 模型种类code或null
     */
    public static String getCode(String key) {
        for (AspectType type : AspectType.values()) {
            if (type.name.equalsIgnoreCase(key)) {
                return type.code;
            } else if (type.code.equalsIgnoreCase(key)) {
                return type.code;
            }
        }
        return null;
    }

    /**
     * 根据code或name获取模型种类，若不存在返回null
     * @param key code或name
     * @return 模型种类或null
     */
    public static AspectType from(String key) {
        for (AspectType type : AspectType.values()) {
            if (type.name.equalsIgnoreCase(key)) {
                return type;
            } else if (type.code.equalsIgnoreCase(key)) {
                return type;
            }
        }
        return null;
    }

    /**
     * 判断是否是通用模型
     * @param aspectType 数字模型类型（时空模型、几何模型、地理模型、气象模型、AI模型、LLM模型、数据表模型、数据模型）
     * @return 是否是通用模型
     */
    public static boolean isGeneral(String aspectType) {
        return GENERAL.getName().equals(aspectType) || GENERAL.getCode().equals(aspectType) ||
                SPACETIME.getName().equals(aspectType) || SPACETIME.getCode().equals(aspectType) ||
                GEOMETRY.getName().equals(aspectType) || GEOMETRY.getCode().equals(aspectType) ||
                GEOGRAPHY.getName().equals(aspectType) || GEOGRAPHY.getCode().equals(aspectType) ||
                ATMOSPHERE.getName().equals(aspectType) || ATMOSPHERE.getCode().equals(aspectType) ||
                AI.getName().equals(aspectType) || AI.getCode().equals(aspectType) ||
                LLM.getName().equals(aspectType) || LLM.getCode().equals(aspectType);
    }

}
