package com.zb.kl.kldtcommons.parser.configurations;

import com.zb.kl.kldtcommons.parser.*;
import com.zb.kl.kldtcommons.parser.managers.InternalAspectManager;
import com.zb.kl.kldtcommons.parser.managers.InternalDigitalSystemManager;
import com.zb.kl.kldtcommons.parser.managers.InternalResourceManager;
import com.zb.kl.kldtcommons.parser.managers.InternalTwinningManager;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 内置模型解析器配置类
 * <p>
 * 每个解析器实例化后会调用init()进行初始化，采用PostConstruct注解
 *
 * @see javax.annotation.PostConstruct
 * @author qianyue
 * @since 2024-04-24
 */
@Configuration
public class BuiltinModelConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public InternalTwinningManager builtinTwinningManager(InternalTwinningParser internalTwinningParser) {
        return new InternalTwinningManager(internalTwinningParser);
    }

    @Bean
    @ConditionalOnMissingBean
    public InternalTwinningParser internalTwinningParser() {
        return new InternalTwinningParser();
    }

    @Bean
    @ConditionalOnMissingBean
    public InternalAspectManager internalAspectManager(InternalAspectParser internalAspectParser) {
        return new InternalAspectManager(internalAspectParser);
    }

    @Bean
    @ConditionalOnMissingBean
    public InternalAspectParser internalAspectParser() {
        return new InternalAspectParser();
    }

    @Bean
    @ConditionalOnMissingBean
    public InternalDigitalSystemManager internalDigitalSystemManager(InternalDigitalSystemParser internalDigitalSystemParser) {
        return new InternalDigitalSystemManager(internalDigitalSystemParser);
    }

    @Bean
    @ConditionalOnMissingBean
    public InternalDigitalSystemParser internalDigitalSystemParser() {
        return new InternalDigitalSystemParser();
    }

    @Bean
    @ConditionalOnMissingBean
    public InternalResourceManager internalResourceManager(InternalResourceParser internalResourceParser) {
        return new InternalResourceManager(internalResourceParser);
    }

    @Bean
    @ConditionalOnMissingBean
    public InternalResourceParser internalResourceParser() {
        return new InternalResourceParser();
    }
}
