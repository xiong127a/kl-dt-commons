package com.zb.kl.kldtmetadata.metadata;

import com.alibaba.fastjson.JSON;
import com.zb.kl.kldtmetadata.metadata.annotations.KLUnvalid;
import com.zb.kl.kldtmetadata.types.LLMType;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.kldtmetadata.types.OriginType;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;


/**
 * 数字模型定义
 *
 * @author qianyue
 * @since 2024-01-09
 */
@Slf4j
@Data
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class AspectDefinition extends BaseModelDefinition {

    private LLMType llmType = LLMType.NOTHING;

    @KLUnvalid
    public static String aspectModel2 = "{\"id\":\"Aspect-2\",\"name\":\"Aspect-2\",\"description\":\"数字模型2\",\"category\":\"几何模型\",\"type\":\"AspectModel\",\"originType\":\"Builtin\",\"parentId\":\"BaseAspect\",\"iconUrl\":\"iconUrl\",\"version\":\"V1\",\"lastModifiedTimestamp\":123456789,\"entityReferences\":{\"lineage\":[],\"reference\":[]},\"configurationTables\":{},\"properties\":[{\"name\":\"doubleProp\",\"description\":\"参数2\",\"dataType\":\"DOUBLE\",\"ordinal\":0,\"dataSchema\":\"\",\"isLocalOnly\":true,\"isPrivate\":true,\"isReadOnly\":true,\"isPersistent\":true,\"isLogged\":true,\"extraInfo\":{}}],\"propertyBinding\":[],\"alertDefinitions\":[],\"serviceDocuments\":[],\"serviceImplementationDocuments\":[],\"eventDefinitions\":[],\"subscriptionDefinitions\":[],\"resources\":{}}";
    @KLUnvalid
    public static String aspectModel3 = "{\"id\":\"Aspect-3\",\"name\":\"Aspect-3\",\"description\":\"数字模型3\",\"category\":\"几何模型\",\"modelType\":\"AspectModel\",\"originType\":\"Builtin\",\"parentId\":\"BaseAspect\",\"iconUrl\":\"iconUrl\",\"version\":\"V1\",\"lastModifiedTimestamp\":123456789,\"entityReferences\":{\"lineage\":[],\"reference\":[]},\"configurationTables\":{},\"properties\":[{\"name\":\"floatProp\",\"description\":\"参数3\",\"dataType\":\"FLOAT\",\"ordinal\":0,\"dataSchema\":\"\",\"isLocalOnly\":true,\"isPrivate\":true,\"isReadOnly\":true,\"isPersistent\":true,\"isLogged\":true,\"extraInfo\":{}}],\"propertyBinding\":[],\"alertDefinitions\":[],\"serviceDefinitions\":[],\"serviceImplementations\":[],\"eventDefinitions\":[],\"subscriptionDefinitions\":[],\"resources\":{}}";

    public static AspectDefinition from(String text) {
        return JSON.parseObject(text, AspectDefinition.class);
    }

    public static void main(String[] args) {
        System.out.println(aspectModel2);
        AspectDefinition definition = AspectDefinition.from(aspectModel2);
        System.out.println(JSON.toJSONString(definition));
    }

    /**
     * 数字系统code
     */
    @Override
    public ModelType getModelType() {
        return ModelType.AspectModel;
    }

    public AspectDefinition build(AspectDefinition base) {

        if (base == null) {
            log.warn("The build parameter cannot be null");
            return null;
        }

        AspectDefinition model = new AspectDefinition();
        buildBase(model);

        model.setLlmType(llmType);
        model.setCategory(category);
        if (StringUtils.isBlank(this.getSkeleton())) {
            model.setSkeleton(base.getSkeleton());
        } else {
            model.setSkeleton(this.getSkeleton());
        }

        // merge the PropertyDefinitiont
        Set<String> collect = this.getProperties().stream().map(PropertyDefinition::getName).collect(Collectors.toSet());
        if (null != this.getProperties() && !this.getProperties().isEmpty()) {
            this.getProperties().parallelStream().forEachOrdered(prop -> {
                prop.setSourceName(this.getName());
                prop.setSourceCode(this.getCode());
                prop.setSourceType(OriginType.UserDef.name());
                model.getProperties().add(prop);
            });
        }
        List<PropertyDefinition> baseProps = base.getProperties();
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
        List<ServiceDefinition> baseServiceDocuments = base.getServices();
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
        List<ServiceImplementationDefinition> baseServiceImplementationDefinitions = base.getServiceImplementations();
        if (null != baseServiceImplementationDefinitions && !baseServiceImplementationDefinitions.isEmpty()) {
            baseServiceImplementationDefinitions.parallelStream().forEachOrdered(prop -> {
                if (!collect3.contains(prop.getName())) {
                    model.getServiceImplementations().add(prop);
                }
            });
        }

        // merge the SubscriptionDefinition
        Set<String> subscriptNameCollect = null;
        List<SubscriptionDefinition> mySubscriptDefins = getSubscriptions();
        if (null != mySubscriptDefins && !mySubscriptDefins.isEmpty()) {

            model.getSubscriptions().addAll(mySubscriptDefins);

            subscriptNameCollect = mySubscriptDefins.stream().map(SubscriptionDefinition::getName).collect(Collectors.toSet());
        }

        List<SubscriptionDefinition> parentSubscriptDefins = base.getSubscriptions();
        if (null != parentSubscriptDefins && !parentSubscriptDefins.isEmpty()) {

            if (null == subscriptNameCollect || subscriptNameCollect.isEmpty()) {

                final Set<String> existSubscriptNames = subscriptNameCollect;
                parentSubscriptDefins.parallelStream().forEachOrdered(subscript -> {
                    if (!existSubscriptNames.contains(subscript.getName())) {
                        model.getSubscriptions().add(subscript);
                    }
                });
            } else {

                model.getSubscriptions().addAll(parentSubscriptDefins);
            }
        }

        return model;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}
