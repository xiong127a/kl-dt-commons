package com.zb.kl.kldtcommons.skeleton;

import cn.hutool.core.bean.BeanUtil;
import com.zb.kl.kldtcommons.managers.AspectModelManager;
import com.zb.kl.kldtcommons.metadata.PropertyDefinition;
import com.zb.kl.kldtcommons.types.DataSet;
import com.zb.kl.kldtcommons.types.basictypes.IBasicType;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @date 2024/3/8 11:36
 * @author chenghuikang
 * @version 1.0
 * @description 孪生体实体
 **/

@Data
@Slf4j
public class DigitalTwinEntity {
    private static final Set<String> INNER_PROPERTIES;

    /**
     * false - 非孪生体实体对象
     * true - 孪生体实体对象
     */
    private boolean isDigitalTwinEntity;

    private LinkedHashMap<String, DigitalTwinProperty> propertyCollection;

    public AspectModel getAspectModel(String propertyName, Class<? extends AspectModel> aspectModelClazz, DataSet dataSet) throws InstantiationException, IllegalAccessException {
        DigitalTwinProperty twinProperty = propertyCollection.get(propertyName);

        if (null != twinProperty){
            return twinProperty.getAspectModel();
        }

        return aspectModelClazz.newInstance();
    }

    public void setAspectModel(String propertyName,AspectModel aspectModel){


//        DigitalTwinProperty prop = new DigitalTwinProperty(getName(), getPropertyDefinitions.get(propertyName), bindingDocument, targetAspectModel);
    }

/*

    public Map<String, AspectModel> getPropertyCollection() {
        return propertyCollection;
    }

    public void setPropertyValue(String propertyName, AspectModel aspectModel) {
        propertyCollection.put(propertyName, aspectModel);
    }

    public AspectModel getPropertyValue(String propertyName) {
        AspectModel aspectModel = propertyCollection.get(propertyName);
        if (null == aspectModel) {

            digitalTwinEntity
        }
        return aspectModel;
    }

    public boolean isDigitalTwinEntity() {
        return isDigitalTwinEntity;
    }

    public void setDigitalTwinEntity(boolean digitalTwinEntity) {
        isDigitalTwinEntity = digitalTwinEntity;
    }
*/


}
