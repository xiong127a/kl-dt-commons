package com.zb.kl.kldtskeleton.skeleton;


import cn.hutool.log.Log;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.kldtmetadata.metadata.PropertyBindingDefinition;
import com.zb.kl.kldtmetadata.metadata.PropertyDefinition;
import com.zb.kl.kldtmetadata.types.AspectType;
import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.kldtmetadata.types.TimeValue;
import com.zb.kl.kldtmetadata.types.basictypes.IBasicType;
import com.zb.kl.kldtskeleton.utils.IgniteCacheAble;
import com.zb.kl.kldtskeleton.utils.SpringContextUtil;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


/**
 * 孪生体属性
 *
 * @author lenovo
 */
public class DigitalTwinProperty {
    private static final Logger LOG = LoggerFactory.getLogger(DigitalTwinProperty.class);

    private final String entityName;

    private final PropertyDefinition definition;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private PropertyBindingDefinition bindingDocument;

    private BaseAspectModel baseAspectModel;

    private DataType dataType;
    private final IgniteCacheAble igniteCacheAble = SpringContextUtil.getBean(IgniteCacheAble.class);

    public DigitalTwinProperty(String entityName, PropertyDefinition definition, PropertyBindingDefinition bindingDocument, BaseAspectModel baseAspectModel) {
        this.entityName = entityName;
        this.definition = definition;

        if (null != definition) {
            this.dataType = DataType.lookup(definition.getDataType());
            if (DataType.ASPECT == dataType) {
                this.bindingDocument = bindingDocument;
                this.baseAspectModel = baseAspectModel;
            }
        }
    }

    public PropertyDefinition getPropertyDefinition() {
        return this.definition;
    }

    public TimeValue getTimeValue(String aspectPropName) throws Exception {
        TimeValue tmpTimeValue;

        if (AspectType.DATA_TABLE.getName().equals(baseAspectModel.getCategory())) {
            LOG.error("The property [{}] is a data table, unusable getTimeValue", aspectPropName);
            return null;
        }

        if (isAspect()) {
            if (null != baseAspectModel && StringUtils.isNotBlank(aspectPropName)) {
                tmpTimeValue = ((AspectModel) baseAspectModel).getPropertyTimeValue(aspectPropName);
                if (null != tmpTimeValue) {

                    return tmpTimeValue;
                }
            }
        } else {
            String entityCode = ThreadLocalUtil.getEntityCode();
            if (StringUtils.isNotBlank(entityCode)) {

                //TODO:get value from redis by entityCode

                Object value = igniteCacheAble.getHashValue(entityCode, aspectPropName);

                if (null != value) {
                    return objectMapper.convertValue(value, TimeValue.class);
                }

                return null;
            }
        }

        tmpTimeValue = new TimeValue(null, null);

        return tmpTimeValue;
    }

    public void setTimeValue(String aspectPropName, IBasicType value, long utcMillis) throws Exception {
        if (isAspect()) {
            if (null == baseAspectModel) {
                LOG.warn("Set value to digital entity [{}]:[{}] failed, aspect model is null.", entityName, definition.getName());

                return;
            }

            ((AspectModel) baseAspectModel).setPropertyValue(aspectPropName, value, utcMillis);
        } else {
            String entityCode = ThreadLocalUtil.getEntityCode();

            igniteCacheAble.addHashValue(entityCode, aspectPropName, objectMapper.writeValueAsString(new TimeValue(System.currentTimeMillis(), value)));
        }
    }

    public BaseAspectModel getAspectModel() {
        return baseAspectModel;
    }

    public void setAspectModel(BaseAspectModel baseAspectModel) {
        this.baseAspectModel = baseAspectModel;
    }

    public DataType getDataType() {

        return dataType;
    }

    private boolean isAspect() {

        return DataType.ASPECT == dataType;
    }
}
