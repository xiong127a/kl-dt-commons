package com.zb.kl.kldtcommons.handlers;

import com.zb.kl.kldtcommons.service.IServiceProvider;
import com.zb.kl.kldtcommons.types.DataSet;
import com.zb.kl.kldtcommons.types.collections.KVCollection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 *  java服务处理器
 *
 * @author demo2
 * @since 2019-08-17
 */
public class JavaServiceHandler extends AbstractServiceHandler {
    private static final Logger LOG = LoggerFactory.getLogger(JavaServiceHandler.class);

    private final Class providerClazz;

    private JavaProcessor processor;

    public JavaServiceHandler(Class providerClazz) {
        this.providerClazz = providerClazz;
    }

    @Override
    protected void initializeHandler() {
        try {
            JavaProcessor instance = Class.forName("com.zb.kl.handlers.JavaProcessorImpl").asSubclass(JavaProcessor.class).newInstance();
            processor = instance.getInstance(providerClazz, getServiceDefinition());

        } catch (Exception e) {

            LOG.error("Java com.zb.kl.kldtcommons.service handler init failed.", e);
        }
    }

    @Override
    protected DataSet internalProcessService(IServiceProvider serviceProvider, KVCollection params) throws Exception {
        return processor.processService(serviceProvider, params);
    }

}
