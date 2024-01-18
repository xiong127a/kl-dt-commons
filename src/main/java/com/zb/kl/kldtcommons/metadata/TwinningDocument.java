package com.zb.kl.kldtcommons.metadata;

import com.alibaba.fastjson.JSON;
import com.zb.kl.kldtcommons.types.ModelType;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 孪生体
 *
 * @author qianyue
 * @since 2024-01-09
 */
@Data
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class TwinningDocument extends BaseModelDocument {

//  private Long entity_id;
//
//  private String className;
//
//  private String implementedShapes;
//
//  private String baseTemplate;
//
//  private String owner;
//
//  private Boolean isSystem;

    private String displayName;

    private String parentId;

    private List<PropertyBindingDocument> propertyBindings = new ArrayList<>();

    @Override
    public ModelType getModelType() {
        return ModelType.DigitalTwin;
    }

    public TwinningDocument build(TwinningDocument base) {

        TwinningDocument model = new TwinningDocument();
        buildBase(model);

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
        List<PropertyDocument> properties = getProperties();
        if (null != properties && !properties.isEmpty()) {
            properties.parallelStream().forEachOrdered(prop -> {
                prop.setSourceName(name);
                prop.setSourceType(getModelType().name());
                model.getProperties().add(prop);
            });
        }
        //merge the ServiceDocument
        List<ServiceDocument> baseServiceDocuments = base.getServices();
        if (null != baseServiceDocuments && !baseServiceDocuments.isEmpty()) {
            baseServiceDocuments.parallelStream().forEachOrdered(prop -> {
                model.getServices().add(prop);
            });
        }
        List<ServiceDocument> serviceDocuments = getServices();
        if (null != serviceDocuments && !serviceDocuments.isEmpty()) {
            serviceDocuments.parallelStream().forEachOrdered(prop -> {
                model.getServices().add(prop);
            });
        }
        // merge the ServiceImplementationDocument
        List<ServiceImplementationDocument> baseServiceImplementationDocuments = base.getServiceImplementations();
        if (null != baseServiceImplementationDocuments && !baseServiceImplementationDocuments.isEmpty()) {
            baseServiceImplementationDocuments.parallelStream().forEachOrdered(prop -> {
                model.getServiceImplementations().add(prop);
            });
        }
        List<ServiceImplementationDocument> serviceImplementationDocuments = getServiceImplementations();
        if (null != serviceImplementationDocuments && !serviceImplementationDocuments.isEmpty()) {
            serviceImplementationDocuments.parallelStream().forEachOrdered(prop -> {
                model.getServiceImplementations().add(prop);
            });
        }
        // merge the PropertyBindingDocument
        List<PropertyBindingDocument> basePropertyBindingDocuments = base.getPropertyBindings();
        if (null != basePropertyBindingDocuments && !basePropertyBindingDocuments.isEmpty()) {
            basePropertyBindingDocuments.parallelStream().forEachOrdered(prop -> {
                model.getPropertyBindings().add(prop);
            });
        }
        List<PropertyBindingDocument> propertyBindingDocuments = getPropertyBindings();
        if (null != propertyBindingDocuments && !propertyBindingDocuments.isEmpty()) {
            propertyBindingDocuments.parallelStream().forEachOrdered(prop -> {
                model.getPropertyBindings().add(prop);
            });
        }
        return model;
    }

    public static TwinningDocument from(String text) {
        return JSON.parseObject(text, TwinningDocument.class);
    }

    public static void main(String[] args) {
        System.out.println(text);
        TwinningDocument document = TwinningDocument.from(text);
        System.out.println(JSON.toJSONString(document));
    }

    public static String text = "{\"id\":\"DigitalTwin-2\",\"name\":\"twinbody2\",\"description\":\"孪生体\",\"type\":\"DigitalTwin\",\"origin\":\"UserDef\",\"parentId\":\"DigitalTwin1\",\"template\":\"DigitalTwin1\",\"iconUrl\":\"iconUrl\",\"version\":\"V1\",\"lastModifiedTimestamp\":123456789,\"entityReferences\":{\"lineage\":[],\"reference\":[]},\"configurationTables\":{},\"properties\":[{\"name\":\"aspect2_2\",\"description\":\"属性2\",\"dataType\":\"ASPECT\",\"ordinal\":0,\"dataSchema\":\"\",\"isLocalOnly\":true,\"isPrivate\":true,\"isReadOnly\":true,\"isPersistent\":true,\"isLogged\":true,\"extraInfo\":{}},{\"name\":\"aspect2_3\",\"description\":\"属性3\",\"dataType\":\"ASPECT\",\"ordinal\":0,\"dataSchema\":\"\",\"isLocalOnly\":true,\"isPrivate\":true,\"isReadOnly\":true,\"isPersistent\":true,\"isLogged\":true,\"extraInfo\":{}}],\"propertyBindings\":[{\"name\":\"aspect2_2\",\"aspectID\":\"Aspect-2\",\"digitalSystemID\":\"digitalSystemID-2\",\"description\":\"数字模型2\",\"extraInfo\":{}},{\"name\":\"aspect2_3\",\"aspectID\":\"Aspect-3\",\"digitalSystemID\":\"digitalSystemID-3\",\"description\":\"数字模型3\",\"extraInfo\":{}}],\"alertDefinitions\":[],\"serviceDocuments\":[{\"name\":\"sumAll\",\"isLocalOnly\":true,\"allowOverride\":false,\"asyncExec\":false,\"description\":\"求和\",\"category\":\"\",\"parameters\":[],\"results\":{\"name\":\"sumResult\",\"description\":\"\",\"dataType\":\"DOUBLE\",\"order\":\"\"},\"resultSchema\":\"\",\"extraInfo\":{}}],\"serviceImplementationDocuments\":[{\"name\":\"sumAll\",\"description\":\"求和\",\"processType\":\"js\",\"extraInfo\":{\"code\":\"result = thiz.sumAspectProp() + thiz.getDouPropertyValue({\\\"aspect\\\":\\\"aspect2_2\\\", \\\"prop\\\":\\\"doubleProp\\\"})+ thiz.getFloPropertyValue({\\\"aspect\\\":\\\"aspect2_3\\\", \\\"prop\\\":\\\"floatProp\\\" });\"}}],\"eventDefinitions\":[],\"subscriptionDefinitions\":[],\"resources\":{}}";
}
