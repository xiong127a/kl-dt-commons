package com.zb.kl.kldtmetadata.metadata;

import com.alibaba.fastjson.JSON;
import com.zb.kl.kldtmetadata.types.ModelType;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @Author: wyt
 * @CreateTime: 2024-12-04  15:12
 * @Description: TODO
 */
@Slf4j
@Getter
@Setter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@Deprecated
public class DataTableDefinition extends BaseModelDefinition{

    private String category;

    @Override
    public ModelType getModelType() {
        return ModelType.DataTable;
    }

    public static DataTableDefinition from(String text) {
        return JSON.parseObject(text, DataTableDefinition.class);
    }

    public DataTableDefinition build(DataTableDefinition dtDef){
        if (dtDef == null) {
            log.warn("The build parameter cannot be null");
            return null;
        }
        DataTableDefinition model = new DataTableDefinition();
        buildBase(model);
        model.setCategory(category);

        if (StringUtils.isBlank(this.getSkeleton())) {
            model.setSkeleton(dtDef.getSkeleton());
        } else {
            model.setSkeleton(this.getSkeleton());
        }

        // merge the PropertyDefinitiont
        Set<String> collect = this.getProperties().stream().map(PropertyDefinition::getName).collect(Collectors.toSet());
        if (null != this.getProperties() && !this.getProperties().isEmpty()) {
            this.getProperties().parallelStream().forEachOrdered(prop -> {
                prop.setSourceName(this.getName());
                prop.setSourceType(getModelType().name());
                model.getProperties().add(prop);
            });
        }
        List<PropertyDefinition> baseProps = dtDef.getProperties();
        if (null != baseProps && !baseProps.isEmpty()) {
            baseProps.parallelStream().forEachOrdered(prop -> {
                if (!collect.contains(prop.getName())) {
                    model.getProperties().add(prop);
                }
            });
        }

        //merge the ServiceDefinition
        Set<String> collect2 = this.getServices().stream().map(ServiceDefinition::getName).collect(Collectors.toSet());
        if (null != this.getServices() && !this.getServices().isEmpty()) {
            this.getServices().parallelStream().forEachOrdered(prop -> {
                model.getServices().add(prop);
            });
        }
        List<ServiceDefinition> baseServiceDocuments = dtDef.getServices();
        if (null != baseServiceDocuments && !baseServiceDocuments.isEmpty()) {
            baseServiceDocuments.parallelStream().forEachOrdered(prop -> {
                if (!collect2.contains(prop.getName())) {
                    model.getServices().add(prop);
                }
            });
        }

        // merge the ServiceImplementationDefinition
        Set<String> collect3 = this.getServiceImplementations().stream().map(ServiceImplementationDefinition::getName).collect(Collectors.toSet());
        if (null != this.getServiceImplementations() && !this.getServiceImplementations().isEmpty()) {
            this.getServiceImplementations().parallelStream().forEachOrdered(prop -> {
                model.getServiceImplementations().add(prop);
            });
        }
        List<ServiceImplementationDefinition> baseServiceImplementationDefinitions = dtDef.getServiceImplementations();
        if (null != baseServiceImplementationDefinitions && !baseServiceImplementationDefinitions.isEmpty()) {
            baseServiceImplementationDefinitions.parallelStream().forEachOrdered(prop -> {
                if (!collect3.contains(prop.getName())) {
                    model.getServiceImplementations().add(prop);
                }
            });
        }

        return model;
    }
}
