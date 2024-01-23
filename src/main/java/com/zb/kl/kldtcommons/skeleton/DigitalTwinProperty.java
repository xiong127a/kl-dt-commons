package com.zb.kl.kldtcommons.skeleton;

import com.zb.kl.kldtcommons.metadata.PropertyBindingDefinition;
import com.zb.kl.kldtcommons.metadata.PropertyDefinition;
import com.zb.kl.kldtcommons.types.TimeValue;
import com.zb.kl.kldtcommons.types.basictypes.IBasicType;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class DigitalTwinProperty {
    private static final Logger LOG = LoggerFactory.getLogger(DigitalTwinProperty.class);

    private String entityName;
    private PropertyDefinition definition;
    private PropertyBindingDefinition bindingDocument;
    private AspectModel aspectModel = null;

    public DigitalTwinProperty(String entityName, PropertyDefinition definition, PropertyBindingDefinition bindingDocument, AspectModel aspectModel) {
        this.entityName = entityName;
        this.definition = definition;
        this.bindingDocument = bindingDocument;
        this.aspectModel = aspectModel;
    }

    public PropertyDefinition getPropertyDocument() {
        return this.definition;
    }

    public TimeValue getTimeValue(String aspectPropName) throws Exception {

        TimeValue tmpTimeValue = null;
        if (null != aspectModel && StringUtils.isNotBlank(aspectPropName)) {

            tmpTimeValue = aspectModel.getPropertyTimeValue(aspectPropName);
            if (null != tmpTimeValue) {

                return tmpTimeValue;
            }
        }

        tmpTimeValue = new TimeValue(null, null);

        return tmpTimeValue;
    }

    public void setTimeValue(String aspectPropName, IBasicType value, long utcMillis) throws Exception {

        if (null == aspectModel) {

            LOG.warn("Set value to digital entity [{}]:[{}] failed, aspect model is null.", entityName, definition.getName());
            return;
        }

        aspectModel.setPropertyValue(aspectPropName, value, utcMillis);
    }

}
