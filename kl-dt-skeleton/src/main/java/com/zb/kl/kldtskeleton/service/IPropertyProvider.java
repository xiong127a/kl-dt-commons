package com.zb.kl.kldtskeleton.service;


import com.zb.kl.kldtmetadata.metadata.PropertyDefinition;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.kldtmetadata.types.basictypes.IBasicType;
import com.zb.kl.kldtskeleton.skeleton.AspectModel;
import com.zb.kl.kldtskeleton.skeleton.BaseAspectModel;

public interface IPropertyProvider {

    default IBasicType getPropertyValue(String propertyName) throws Exception {

        throw new UnsupportedOperationException();
    }

    default void setPropertyValue(String propertyName, IBasicType propertyValue) throws Exception {

        throw new UnsupportedOperationException();
    }

    /**
     * Get the property's definition by property name, include the one defined in parent template.
     *
     * @param propertyName The property name
     * @return Definition of the property
     */
    default PropertyDefinition getFamilyPropertyDefinition(String propertyName) {

        throw new UnsupportedOperationException();
    }

    /**
     * Whether the property name is exists, include the existence in parent.
     *
     * @param propertyName The property name
     * @return true: exists; false: not exists
     */
    boolean hasProperty(String propertyName);

    /**
     * Get the property type of a property, and include the one in parent.
     *
     * @param propertyName The property name
     * @return The type of the property.
     */
    default DataType getPropertyType(String propertyName) {

        throw new UnsupportedOperationException();
    }

    /**
     *
     *
     * @param propertyName the digital twin propery name
     * @return the aspect bind on this digital twin property
     */
    default BaseAspectModel getAspect(String propertyName) throws Exception {

        throw new UnsupportedOperationException();
    }

    /**
     *
     * @param propertyName the digital twin propery name
     * @param data the value be set to aspect property
     */
    default void setAspectValue(String propertyName, DataSet data) throws Exception {

        throw new UnsupportedOperationException();
    }

    /**
     *
     * @param propertyName the digital twin property name. return all aspect
     *                    values when propertyName is null.
     * @param aspectPropNames the value be get from aspect properties
     * @return the values get from aspect
     */
    default DataSet getAspectValue(String propertyName, String... aspectPropNames) throws Exception {

        throw new UnsupportedOperationException();
    }

    String getCode();
}
