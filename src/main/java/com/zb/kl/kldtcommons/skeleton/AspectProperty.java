package com.zb.kl.kldtcommons.skeleton;

import com.zb.kl.kldtcommons.metadata.PropertyDefinition;
import com.zb.kl.kldtcommons.types.TimeValue;
import com.zb.kl.kldtcommons.types.basictypes.IBasicType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AspectProperty {
    private static final Logger LOG = LoggerFactory.getLogger(AspectProperty.class);

    private String thingName;
    private PropertyDefinition definition;
    private TimeValue localTimeValue = null;

    public AspectProperty(String thingName, PropertyDefinition definition) {
        this.thingName = thingName;
        this.definition = definition;
    }

    public PropertyDefinition getPropertyDocument() {
        return this.definition;
    }

    public TimeValue getTimeValue() {

        if (this.localTimeValue != null) {

            return this.localTimeValue;
        }


        TimeValue tmpTimeValue = null;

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

        this.localTimeValue = newTimeValue.clone();
    }

}
