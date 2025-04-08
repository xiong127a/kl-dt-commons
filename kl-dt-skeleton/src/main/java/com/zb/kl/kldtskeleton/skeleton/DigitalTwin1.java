package com.zb.kl.kldtskeleton.skeleton;

import com.zb.kl.kldtmetadata.metadata.annotations.*;
import com.zb.kl.kldtmetadata.types.basictypes.BasicDouble;
import com.zb.kl.kldtmetadata.types.basictypes.BasicInteger;
import com.zb.kl.kldtmetadata.types.basictypes.IBasicType;

import java.util.List;

@KLPropertyDefinitions(properties = {
        @KLPropertyDefinition(code = "aspect1", name = "aspect1", description = "属性1", dataType = "ASPECT"),
        @KLPropertyDefinition(code = "aspect2", name = "aspect2", description = "属性2", dataType = "ASPECT")
})
@KLPropertyBindings(properties = {
        @KLPropertyBinding(name = "aspect1", aspectID = "AspectModel1", description = "数字模型1"),
        @KLPropertyBinding(name = "aspect2", aspectID = "Aspect-2", description = "数字模型2")
})
@KLDigitalTwin(code = "DigitalTwin1", disable = true)
public class DigitalTwin1 extends DigitalTwin {

    private List<DigitalTwin> children;


    @KLServiceDefinition(code = "parentService", name = "parentService", description = "获取父节点的所有服务")
    public void parentService() throws Exception {
        System.out.println("服务调用成功");
    }

    @KLServiceDefinition(code = "setAspectProp", name = "setAspectProp", description = "设置数字模型参数")
    public void setAspectProp(
            @KLServiceParameter(code = "aspect", name = "aspect", description = "属性名称", dataType = "STRING", extraInfos = {"isRequired:true"}) String aspect,
            @KLServiceParameter(code = "prop", name = "prop", description = "Property name", dataType = "STRING", extraInfos = {"isRequired:true"}) String prop,
            @KLServiceParameter(code = "value", name = "value", description = "Property name", dataType = "STRING", extraInfos = {"isRequired:true"}) IBasicType value
    ) throws Exception {
        setPropertyValue(aspect, prop, value);
    }

    @KLServiceDefinition(code = "sumAspectProp", name = "sumAspectProp", description = "求和")
    @KLServiceResult(code = "result", name = "result", description = "template", dataType = "DOUBLE")
    public Double sumAspectProp() throws Exception {
//        IBasicType doubleProp = getPropertyValue("aspect2", "doubleProp");
//        return  ((BasicDouble) doubleProp).getValue();

        IBasicType intProp = getPropertyValue("aspect1", "intProp");
        IBasicType doubleProp = getPropertyValue("aspect2", "doubleProp");
        return ((BasicInteger) intProp).getValue() + ((BasicDouble) doubleProp).getValue();
    }

}
