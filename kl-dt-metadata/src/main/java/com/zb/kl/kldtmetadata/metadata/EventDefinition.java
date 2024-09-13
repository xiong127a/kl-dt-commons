package com.zb.kl.kldtmetadata.metadata;

import com.zb.kl.kldtmetadata.types.BaseObject;
import com.zb.kl.kldtmetadata.types.EventType;
import com.zb.kl.kldtmetadata.types.ISourceObject;
import com.zb.kl.kldtmetadata.types.MemberType;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 事件定义
 *
 * @author qianyue
 * @since 2024-04-15
 */
@Setter
@Getter
public class EventDefinition extends BaseObject implements ISourceObject {

    /**
     * 内置BUILTIN、用户自定义USER_DEF
     */
    private EventType eventType = EventType.UNKNOWN;

    /**
     * 告警ALERT、事件EVENT
     */
    private String category;

    /**
     * 属性、服务、关系、孪生体、孪生体实体
     */
    private MemberType memberType;

    private List<FieldDefinition> fields;

    private String sourceType;
    private String sourceCode;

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
