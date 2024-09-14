package com.zb.kl.kldtmetadata.metadata;

import com.zb.kl.kldtmetadata.types.BaseObject;
import com.zb.kl.kldtmetadata.types.EventType;
import com.zb.kl.kldtmetadata.types.ISourceObject;
import com.zb.kl.kldtmetadata.types.MemberType;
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
     * 内置BUILTIN、用户自定义USER_DEF
     */
    EventType eventType = EventType.UNKNOWN;

    /**
     * 属性、服务、关系、孪生体、孪生体实体
     */
    MemberType memberType;

    String sourceType;
    String sourceCode;
    /**
     * 事件分类，ALERT、EVENT
     */
    String category;
    /**
     * 事件定义类型，BUILT-IN、USER-DEF
     */
    String kind;
    /**
     * 内置事件类型，PROPERTY、RELATION、SERVICE、DIGITALTWIN、ENTITY
     */
    String type;
    /**
     * 事件字段定义
     */
    List<FieldDefinition> fields;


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
