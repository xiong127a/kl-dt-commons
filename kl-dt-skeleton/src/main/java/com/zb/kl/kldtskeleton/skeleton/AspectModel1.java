package com.zb.kl.kldtskeleton.skeleton;


import com.zb.kl.kldtmetadata.metadata.annotations.KLAspectModel;
import com.zb.kl.kldtmetadata.metadata.annotations.KLPropertyDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLPropertyDefinitions;

@KLPropertyDefinitions(properties = {
        @KLPropertyDefinition(code = "strProp", name = "strProp", description = "属性strProp", dataType = "STRING", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(code = "intProp", name = "intProp", description = "属性intProp", dataType = "INT", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"})
})
//@KLAspectModel(code = "AspectModel1")
@KLAspectModel
public class AspectModel1 extends AspectModel {

}
