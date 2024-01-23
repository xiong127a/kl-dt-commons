package com.zb.kl.kldtcommons.entities.interfaces;


import com.zb.kl.kldtcommons.metadata.PropertyDefinition;
import com.zb.kl.kldtcommons.types.DataType;
import com.zb.kl.kldtcommons.types.IBaseObject;
import com.zb.kl.kldtcommons.types.basictypes.IBasicType;

public interface IPropertyProvider extends IBaseObject {

    default IBasicType getPropertyValue(String propertyName) throws Exception {

        throw new UnsupportedOperationException();
    }

    default void setPropertyValue(String propertyName, IBasicType propertyValue) throws Exception {

        throw new UnsupportedOperationException();
    }

    default PropertyDefinition getFamilyPropertyDefinition(String propertyName) {

        throw new UnsupportedOperationException();
    }

    boolean hasProperty(String propertyName);

    default DataType getPropertyType(String propertyName) {

        throw new UnsupportedOperationException();
    }

}
