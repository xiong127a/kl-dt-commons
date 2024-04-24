package com.zb.kl.kldtcommons.parser.configurations;

import com.zb.kl.kldtcommons.parser.AspectParser;
import com.zb.kl.kldtcommons.parser.DigitalSystemParser;
import com.zb.kl.kldtcommons.parser.ResourceParser;
import com.zb.kl.kldtcommons.parser.TwinningParser;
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
    public TwinningParser twinningParser() {
        return new TwinningParser();
    }

    @Bean
    @ConditionalOnMissingBean
    public AspectParser aspectParser() {
        return new AspectParser();
    }

    @Bean
    @ConditionalOnMissingBean
    public DigitalSystemParser digitalSystemParser() {
        return new DigitalSystemParser();
    }

    @Bean
    @ConditionalOnMissingBean
    public ResourceParser resourceParser() {
        return new ResourceParser();
    }
}
