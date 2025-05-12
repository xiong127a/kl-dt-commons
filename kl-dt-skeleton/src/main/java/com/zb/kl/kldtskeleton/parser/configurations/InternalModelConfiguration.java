package com.zb.kl.kldtskeleton.parser.configurations;

import com.zb.kl.kldtskeleton.parser.*;
import com.zb.kl.kldtskeleton.parser.managers.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

/**
 * 内置模型解析器配置类
 * <p>
 * 每个解析器实例化后会调用init()进行初始化，采用PostConstruct注解
 *
 * @see jakarta.annotation.PostConstruct
 * @author qianyue
 * @since 2024-04-24
 */
public class InternalModelConfiguration {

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
        System.out.println("internalResourceManager bean init ~~~");
        InternalResourceManager internalResourceManager = new InternalResourceManager(internalResourceParser);
        internalResourceManager.init();
        return internalResourceManager;
    }

    @Bean
    @ConditionalOnMissingBean
    public InternalResourceParser internalResourceParser() {
        return new InternalResourceParser();
    }

    @Bean
    @ConditionalOnMissingBean
    public InternalAiToolsManager internalAiToolManager(InternalAiToolsParser internalAiToolsParser) {
        System.out.println("InternalAiToolsManager bean init ~~~");
        InternalAiToolsManager internalAiToolManager = new InternalAiToolsManager(internalAiToolsParser);
        internalAiToolManager.init();
        return internalAiToolManager;
    }

    @Bean
    @ConditionalOnMissingBean
    public InternalAiToolsParser internalAiToolsParser() {
        return new InternalAiToolsParser();
    }

    @Bean
    @ConditionalOnMissingBean
    public InternalScriptFunctionLibraryManager internalScriptFunctionLibraryManager() throws Exception {
        return InternalScriptFunctionLibraryManager.getInstance();
    }
}
