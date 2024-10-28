package com.zb.kl.kldtskeleton.skeleton;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.kldtmetadata.metadata.PropertyBindingDefinition;
import com.zb.kl.kldtmetadata.metadata.PropertyDefinition;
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
    private AspectModel aspectModel;
    private DataType dataType;
    private final IgniteCacheAble igniteCacheAble = SpringContextUtil.getBean(IgniteCacheAble.class);

    public DigitalTwinProperty(String entityName, PropertyDefinition definition, PropertyBindingDefinition bindingDocument, AspectModel aspectModel) {
        this.entityName = entityName;
        this.definition = definition;

        if (null != definition) {
            this.dataType = DataType.lookup(definition.getDataType());
            if (DataType.ASPECT == dataType || DataType.DATA_SCHEMA == dataType) {
                this.bindingDocument = bindingDocument;
                this.aspectModel = aspectModel;
            }
        }
    }

    public PropertyDefinition getPropertyDefinition() {
        return this.definition;
    }

    public TimeValue getTimeValue(String aspectPropName) throws Exception {
        TimeValue tmpTimeValue;

        if (isAspect()) {
            if (null != aspectModel && StringUtils.isNotBlank(aspectPropName)) {

                tmpTimeValue = aspectModel.getPropertyTimeValue(aspectPropName);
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
        if (isAspect() || isDataSchema()) {
            if (null == aspectModel) {
                LOG.warn("Set value to digital entity [{}]:[{}] failed, aspect model is null.", entityName, definition.getName());

                return;
            }

            aspectModel.setPropertyValue(aspectPropName, value, utcMillis);
        } else {
            String entityCode = ThreadLocalUtil.getEntityCode();

            igniteCacheAble.addHashValue(entityCode, aspectPropName, objectMapper.writeValueAsString(new TimeValue(System.currentTimeMillis(), value)));
        }
    }

    private boolean isDataSchema() {
        return DataType.DATA_SCHEMA == dataType;
    }

    public AspectModel getAspectModel() {
        return aspectModel;
    }

    public void setAspectModel(AspectModel aspectModel) {
        this.aspectModel = aspectModel;
    }

    public DataType getDataType() {

        return dataType;
    }

    private boolean isAspect() {

        return DataType.ASPECT == dataType;
    }
}
