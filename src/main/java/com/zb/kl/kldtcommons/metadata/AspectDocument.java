package com.zb.kl.kldtcommons.metadata;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.zb.kl.kldtcommons.types.ModelType;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;


/**
 * 数字模型定义
 *
 * @author qianyue
 * @since 2024-01-09
 */
@Data
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class AspectDocument extends BaseModelDocument {

    private String category;

    private String skeleton;

    private List<PropertyDocument> properties = new ArrayList<>();

    private List<ServiceDocument> serviceDocuments = new ArrayList<>();

    private List<ServiceImplementationDocument> serviceImplementationDocuments = new ArrayList<>();

    @Override
    public ModelType getType() {
        return ModelType.AspectModel;
    }

    public AspectDocument build(AspectDocument base) {

        AspectDocument model = new AspectDocument();
        buildBase(model);

        model.setCategory(category);
        if (StringUtils.isBlank(skeleton)) {
            model.setSkeleton(base.getSkeleton());
        } else {
            model.setSkeleton(skeleton);
        }
        // merge the PropertyDocument
        List<PropertyDocument> baseProps = base.getProperties();
        if (null != baseProps && !baseProps.isEmpty()) {
            baseProps.parallelStream().forEachOrdered(prop -> {
                model.getProperties().add(prop);
            });
        }
        if (null != properties && !properties.isEmpty()) {
            properties.parallelStream().forEachOrdered(prop -> {
                prop.setSourceName(name);
                prop.setSourceType(getType().name());
                model.getProperties().add(prop);
            });
        }
        //merge the ServiceDocument
        List<ServiceDocument> baseServiceDocuments = base.getServiceDocuments();
        if (null != baseServiceDocuments && !baseServiceDocuments.isEmpty()) {
            baseServiceDocuments.parallelStream().forEachOrdered(prop -> {
                model.getServiceDocuments().add(prop);
            });
        }
        if (null != serviceDocuments && !serviceDocuments.isEmpty()) {
            serviceDocuments.parallelStream().forEachOrdered(prop -> {
                model.getServiceDocuments().add(prop);
            });
        }
        // merge the ServiceImplementationDocument
        List<ServiceImplementationDocument> baseServiceImplementationDocuments = base.getServiceImplementationDocuments();
        if (null != baseServiceImplementationDocuments && !baseServiceImplementationDocuments.isEmpty()) {
            baseServiceImplementationDocuments.parallelStream().forEachOrdered(prop -> {
                model.getServiceImplementationDocuments().add(prop);
            });
        }
        if (null != serviceImplementationDocuments && !serviceImplementationDocuments.isEmpty()) {
            serviceImplementationDocuments.parallelStream().forEachOrdered(prop -> {
                model.getServiceImplementationDocuments().add(prop);
            });
        }
        return model;
    }

    public static AspectDocument from(String text) {
        return JSON.parseObject(text, AspectDocument.class);
    }

    public static void main(String[] args) {
        System.out.println(aspectModel2);
        AspectDocument document = AspectDocument.from(aspectModel2);
        System.out.println(JSONObject.toJSONString(document));
    }

    public static String aspectModel2 = "{\"id\":\"Aspect-2\",\"name\":\"Aspect-2\",\"description\":\"数字模型2\",\"category\":\"几何模型\",\"type\":\"AspectModel\",\"originType\":\"Builtin\",\"parentId\":\"BaseAspect\",\"iconUrl\":\"iconUrl\",\"version\":\"V1\",\"lastModifiedTimestamp\":123456789,\"entityReferences\":{\"lineage\":[],\"reference\":[]},\"configurationTables\":{},\"properties\":[{\"name\":\"doubleProp\",\"description\":\"参数2\",\"dataType\":\"DOUBLE\",\"ordinal\":0,\"dataSchema\":\"\",\"isLocalOnly\":true,\"isPrivate\":true,\"isReadOnly\":true,\"isPersistent\":true,\"isLogged\":true,\"extraInfo\":{}}],\"propertyBinding\":[],\"alertDefinitions\":[],\"serviceDocuments\":[],\"serviceImplementationDocuments\":[],\"eventDefinitions\":[],\"subscriptionDefinitions\":[],\"resources\":{}}";

    public static String aspectModel3 = "{\"id\":\"Aspect-3\",\"name\":\"Aspect-3\",\"description\":\"数字模型3\",\"category\":\"几何模型\",\"modelType\":\"AspectModel\",\"originType\":\"Builtin\",\"parentId\":\"BaseAspect\",\"iconUrl\":\"iconUrl\",\"version\":\"V1\",\"lastModifiedTimestamp\":123456789,\"entityReferences\":{\"lineage\":[],\"reference\":[]},\"configurationTables\":{},\"properties\":[{\"name\":\"floatProp\",\"description\":\"参数3\",\"dataType\":\"FLOAT\",\"ordinal\":0,\"dataSchema\":\"\",\"isLocalOnly\":true,\"isPrivate\":true,\"isReadOnly\":true,\"isPersistent\":true,\"isLogged\":true,\"extraInfo\":{}}],\"propertyBinding\":[],\"alertDefinitions\":[],\"serviceDefinitions\":[],\"serviceImplementations\":[],\"eventDefinitions\":[],\"subscriptionDefinitions\":[],\"resources\":{}}";
}
