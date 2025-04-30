package com.zb.kl.kldtmetadata.metadata.annotations;

import java.lang.annotation.*;

@Inherited  // 子类也会继承这个注解
@Target(ElementType.TYPE)   // 该注解可以应用于类、接口（包括注解类型）或枚举声明
@Retention(RetentionPolicy.RUNTIME)     // 该注解在运行时可以通过反射访问。这意味着你可以在运行时通过反射机制获取到这个注解的信息
public @interface KLRelationDefinitions {
    KLRelationDefinition[] relations();
}
