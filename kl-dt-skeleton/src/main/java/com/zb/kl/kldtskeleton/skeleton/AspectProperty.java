package com.zb.kl.kldtskeleton.skeleton;


import com.zb.kl.kldtmetadata.metadata.PropertyDefinition;
import com.zb.kl.kldtmetadata.types.TimeValue;
import com.zb.kl.kldtmetadata.types.basictypes.IBasicType;


/**
 * 数字模型属性
 *
 * @author lenovo
 */
public class AspectProperty {
    private String thingName;

    private PropertyDefinition definition;

    private TimeValue localTimeValue = null;

    public AspectProperty(String thingName, PropertyDefinition definition) {
        this.thingName = thingName;
        this.definition = definition;
    }

    public AspectProperty() {
    }

    public PropertyDefinition getPropertyDefinition() {
        return this.definition;
    }

    public void setPropertyDefinition(PropertyDefinition definition) {
        this.definition = definition;
    }

    public TimeValue getTimeValue() {
        if (this.localTimeValue != null) {
            return this.localTimeValue;
        }

        TimeValue tmpTimeValue;
        IBasicType defaultValue = definition.getDefaultValue();

        if (defaultValue != null) {
            tmpTimeValue = new TimeValue(System.currentTimeMillis(), defaultValue);
            setTimeValue(tmpTimeValue);

            return tmpTimeValue;
        }

        tmpTimeValue = new TimeValue(null, null);
        setTimeValue(tmpTimeValue);

        return tmpTimeValue;
    }

    public void setTimeValue(TimeValue newTimeValue) {
//        this.localTimeValue = newTimeValue.clone();
        this.localTimeValue = newTimeValue;
    }

    public String getThingName() {
        return thingName;
    }

    public void setThingName(String thingName) {
        this.thingName = thingName;
    }
}
