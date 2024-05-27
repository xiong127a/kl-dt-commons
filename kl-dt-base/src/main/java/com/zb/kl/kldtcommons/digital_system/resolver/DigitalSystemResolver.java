package com.zb.kl.kldtcommons.digital_system.resolver;

import cn.hutool.core.util.ObjectUtil;
import com.zb.kl.kldtcommons.digital_system.definition.DigitalSystemData;
import com.zb.kl.kldtcommons.metadata.annotations.KLDigitalSystem;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.core.type.ClassMetadata;
import org.springframework.core.type.classreading.CachingMetadataReaderFactory;
import org.springframework.core.type.classreading.MetadataReader;
import org.springframework.core.type.classreading.MetadataReaderFactory;
import org.springframework.util.ClassUtils;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * @author: guo hao
 * @date: 2024/2/2 11:52
 * @description: digital system resolver
 */
@Slf4j
@Deprecated
public class DigitalSystemResolver implements Resolver {

    /**
     * base package
     */
    private static final String BASE_PACKAGE = "com.zb.kl.kldtcommons";

    /**
     * resource suffix
     */
    private static final String RESOURCE_SUFFIX = "/**/*.class";

    private DigitalSystemResolver() {
    }

    private static final class InstanceHolder {

        static final DigitalSystemResolver INSTANCE = new DigitalSystemResolver();

    }

    /**
     * get instance
     * @return
     */
    public static DigitalSystemResolver getInstance() {
        return InstanceHolder.INSTANCE;
    }

    @Override
    public Map<String, DigitalSystemData> resolver(String basePackage) {

        ResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        MetadataReaderFactory factory = new CachingMetadataReaderFactory(resolver);

        try {

            if (!StringUtils.hasText(basePackage)) {
                basePackage = BASE_PACKAGE;
            }

            String pattern = ResourcePatternResolver.CLASSPATH_ALL_URL_PREFIX +
                    ClassUtils.convertClassNameToResourcePath(basePackage) + RESOURCE_SUFFIX;

            Resource[] resources = resolver.getResources(pattern);

            MetadataReader reader;
            ClassMetadata classMetadata;
            String className;
            Class<?> clazz;
            KLDigitalSystem annotation;
            String digitalSystem;
            DigitalSystemData digitalSystemData;
            Map<String, DigitalSystemData> digitalSystemDataMap = new HashMap<>();
            for (Resource resource : resources) {

                reader = factory.getMetadataReader(resource);
                classMetadata = reader.getClassMetadata();
                className = classMetadata.getClassName();
                clazz = Class.forName(className);

                if (!clazz.isAnnotationPresent(KLDigitalSystem.class)) {
                    continue;
                }

                annotation = clazz.getAnnotation(KLDigitalSystem.class);

                if (!StringUtils.hasText(digitalSystem = annotation.name())) {
                    continue;
                }

                if (ObjectUtil.isEmpty(digitalSystemData = digitalSystemDataMap.get(digitalSystem))) {
                    digitalSystemData = DigitalSystemData.builder()
                            .digitalSystemCode(digitalSystem)
                            .build();
                }

//                if (annotation.isDigitalSystem()) {
                    digitalSystemData.setDigitalSystemPath(className);
//                }

//                if (annotation.isDigitalSystemConnParam()) {
                    digitalSystemData.setDigitalSystemConnectionPath(className);
//                }

                digitalSystemDataMap.put(digitalSystem, digitalSystemData);
            }

            return digitalSystemDataMap;

        } catch (Exception e) {
            log.error("Failed to resolver digital-system-annotation!", e);
            return Collections.emptyMap();
        }
    }

}
