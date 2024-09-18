package com.zb.kl.kldtmetadata.metadata;

import com.zb.kl.kldtmetadata.types.*;
import lombok.Getter;
import lombok.Setter;
import lombok.AccessLevel;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

import java.util.List;

/**
 * 事件定义
 *
 * @author qianyue
 * @since 2024-04-15
 */
@Setter
@Getter
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EventDefinition extends BaseObject implements ISourceObject {

    /**
     * 属性、服务、关系、孪生体、孪生体实体
     */
    MemberType memberType = MemberType.Property;
    /**
     * 事件分类，ALERT、EVENT
     */
    EventCategory category;
    /**
     * 事件定义类型，BUILT-IN、USER-DEF
     */
    EventKind kind;
    /**
     * 内置事件类型，PROPERTY、RELATION、SERVICE、DIGITALTWIN、ENTITY
     */
    EventType type = EventType.UNKNOWN;
    /**
     * 事件字段定义
     */
    List<FieldDefinition> fields;

    String sourceType;
    String sourceCode;
    @Override
    public String getSourceType() {
        return sourceType;
    }

    @Override
    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }

    @Override
    public String getSourceCode() {
        return sourceCode;
    }

    @Override
    public void setSourceCode(String sourceCode) {
        this.sourceCode = sourceCode;
    }


}
