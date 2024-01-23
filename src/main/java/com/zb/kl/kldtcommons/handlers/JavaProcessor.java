package com.zb.kl.kldtcommons.handlers;

import com.zb.kl.kldtcommons.metadata.DataSchemaDefinition;
import com.zb.kl.kldtcommons.metadata.FieldDefinition;
import com.zb.kl.kldtcommons.metadata.ServiceDefinition;
import com.zb.kl.kldtcommons.metadata.annotations.KLServiceDefinition;
import com.zb.kl.kldtcommons.metadata.annotations.KLServiceParameter;
import com.zb.kl.kldtcommons.types.DataSet;
import com.zb.kl.kldtcommons.types.DataType;
import com.zb.kl.kldtcommons.types.basictypes.IBasicType;
import com.zb.kl.kldtcommons.types.collections.KVCollection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.annotation.Annotation;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

final class JavaProcessor {

    private static final Logger LOG = LoggerFactory.getLogger(JavaProcessor.class);

    private static Map<Class<?>, Method[]> methodsMap;
    private static Map<Class<?>, Map<String, JavaProcessor>> reflectionProcessorMap;

    private Class<?> clazz;
    private Class<?>[] parameterTypes;
    private String[] parameterNames;
    private DataType[] dataTypes;
    private Object[] defaultValues;
    private DataType resultType;
    private String resultName;
    private Method method;

    static {

        methodsMap = new HashMap<Class<?>, Method[]>();
        reflectionProcessorMap = new ConcurrentHashMap<Class<?>, Map<String, JavaProcessor>>();
    }

    private JavaProcessor(Class<?> clazz, ServiceDefinition serviceDefinition) throws Exception {

        parameterTypes = null;
        parameterNames = new String[0];
        dataTypes = new DataType[0];
        defaultValues = new Object[0];
        resultType = DataType.NOTHING;
        resultName = "?????";
        method = null;

        this.clazz = clazz;

        init(clazz, serviceDefinition);
    }

    public static JavaProcessor getInstance(Class<?> clazz,
                                            ServiceDefinition serviceDefinition) throws Exception {

        initAndCache(clazz, serviceDefinition, null);

        return reflectionProcessorMap.get(clazz).get(serviceDefinition.getName());
    }

    private static void initAndCache(Class<?> clazz, ServiceDefinition serviceDefinition,
                                     JavaProcessor processor) throws Exception {

        String serviceName = serviceDefinition.getName();
        if (!reflectionProcessorMap.containsKey(clazz) || !reflectionProcessorMap.get(clazz).containsKey(serviceName)) {

            Map<String, JavaProcessor> classMap = reflectionProcessorMap.get(clazz);
            if (classMap == null) {

                classMap = new HashMap<String, JavaProcessor>();
                reflectionProcessorMap.put(clazz, classMap);
            }

            if (!classMap.containsKey(serviceName)) {

                synchronized (classMap) {

                    if (classMap.containsKey(serviceName)) {

                        return;
                    }

                    if (processor == null) {

                        processor = new JavaProcessor(clazz, serviceDefinition);
                    }

                    classMap.put(serviceName, processor);
                }
            }
        }
    }

    private void init(Class<?> clazz, ServiceDefinition serviceDefinition) throws Exception {

        String serviceName = serviceDefinition.getName();
        boolean isFinded = false;
        for (Method m : getMethods(clazz)) {

            KLServiceDefinition serviceDefAnnt = m.getAnnotation(KLServiceDefinition.class);
            if (null == serviceDefAnnt) {

                continue;
            }

            if (m.getName().equalsIgnoreCase(serviceName)) {
                isFinded = compareJavaMethodToServiceDocument(serviceDefinition, m);
                if (isFinded) {
                    break;
                } else {
                    continue;
                }
            }
        }
        if (null == method || !isFinded) {

            throw new Exception("Unable to bind service [" + serviceName + "] to method on class [" + clazz.getName() + "]");
        }
    }

    private boolean compareJavaMethodToServiceDocument(ServiceDefinition serviceDefinition, Method method) {

        this.method = method;

        method.setAccessible(true);

        FieldDefinition result = serviceDefinition.getResults();
        if (null != result) {

            resultType = DataType.fromFriendlyName(result.getDataType());
            resultName = result.getName();
        }

        parameterTypes = method.getParameterTypes();
        int methodParamLen = parameterTypes.length;
        int serviceParametersCount = serviceDefinition.getParameters().size();
        if (methodParamLen <= 0) {

            return 0 == serviceParametersCount;
        }

        parameterNames = new String[methodParamLen];
        dataTypes = new DataType[methodParamLen];
        defaultValues = new Object[methodParamLen];

        Annotation[][] parameterAnnotations = method.getParameterAnnotations();
        int argIndex = 0;
        for (Annotation[] annotations : parameterAnnotations) {

            for (Annotation annotation : annotations) {

                if (!(annotation instanceof KLServiceParameter)) {

                    continue;
                }

                KLServiceParameter paramAnnotation = (KLServiceParameter) annotation;
                String paramName = paramAnnotation.name();
                parameterNames[argIndex] = paramName;
                dataTypes[argIndex] = DataType.valueOf(paramAnnotation.dataType());

                FieldDefinition fd = serviceDefinition.getParamDefinition(paramName);
                if (fd == null) {

                    break;
                }

                if (fd.getDefaultValue() != null) {

                    defaultValues[argIndex] = fd.getDefaultValue().clone();
                }

                break;
            }

            argIndex++;
        }

        return argIndex == serviceParametersCount;
    }

    private Method[] getMethods(Class<?> clazz) {

        if (!methodsMap.containsKey(clazz)) {

            synchronized (methodsMap) {

                if (!methodsMap.containsKey(clazz)) {

                    methodsMap.put(clazz, clazz.getMethods());
                }
            }
        }
        return methodsMap.get(clazz);
    }

    public DataSet processService(Object serviceProvider, KVCollection params) throws Exception {

        if (LOG.isDebugEnabled()) {

            LOG.debug("Execute method[{}] on Object[{}]--is instanceof [{}].", method, serviceProvider, clazz);
            //LOG.debug("[{}]-- [{}].", serviceProvider.getClass(),  serviceProvider.getClass().getClassLoader());
            //LOG.debug("[{}]-- [{}].", clazz,  clazz.getClassLoader());
        }

        /*praper the arguments*/
        Object[] arglist = new Object[parameterTypes.length];
        if (null != params) {

            int idx = 0;
            for (String param : parameterNames) {

                Object oValue = params.getValue(param);
                if (oValue != null) {

                    arglist[idx] = parameterTypes[idx].cast(DataType.convertToPrimitive(oValue, dataTypes[idx]).getValue());

                    idx++;
                    continue;
                }

                oValue = defaultValues[idx];
                if (null == oValue) {

                    idx++;
                    continue;
                }

                try {

                    arglist[idx] = parameterTypes[idx].cast(oValue);

                    idx++;
                    continue;
                } catch (ClassCastException exp) {

                    if (LOG.isDebugEnabled()) {

                        LOG.debug("WARNING: Got casting exception from [{}] to [{}] - [{}]. Making another attempt...",
                                oValue, parameterTypes[idx], exp.getMessage());
                    }

                    if (oValue instanceof IBasicType) {

                        arglist[idx] = parameterTypes[idx].cast(((IBasicType) oValue).getValue());

                        idx++;
                        continue;
                    }

                    throw exp;
                }
            }

        }

        Object retobj = null;
        try {

            LOG.info("ServiceProvider:[{}], methodName:[{}],parameterNames:[{}], params[{}], arglist:[{}]", serviceProvider, method.getName(), parameterNames, params, arglist);
            retobj = method.invoke(serviceProvider, arglist);
        } catch (InvocationTargetException eInvoke) {

            LOG.error("java service handler execution failed.", eInvoke);

            Throwable cause = eInvoke.getCause();
            if (cause instanceof NoClassDefFoundError || cause instanceof IllegalAccessError
                    || cause instanceof VerifyError || cause instanceof NoSuchMethodError
                    || cause instanceof NullPointerException) {
                LOG.error("java service handler execution failed.", eInvoke);
            }

            if (cause instanceof Exception) {

                throw (Exception) cause;
            }

            throw new Exception(cause.getMessage());
        }

        if (retobj == null) {

            return new DataSet();
        }

        if (retobj instanceof DataSet) {

            return (DataSet) retobj;
        }

        if (resultType != DataType.NOTHING) {

            IBasicType returnObject = DataType.convertToPrimitive(retobj, resultType);

            return createDataSetFromPrimitive(resultName, returnObject);
        }

        return new DataSet();
    }

    private static DataSet createDataSetFromPrimitive(String fieldName, IBasicType value) throws Exception {

        if (value.getDataType() == DataType.DATASET) {

            return (DataSet) value.getValue();
        }

        DataSchemaDefinition t = new DataSchemaDefinition();
        t.addFieldDefinition(new FieldDefinition(fieldName, value.getDataType().name()));
        DataSet table = new DataSet();
        table.setDataSchema(t);
        KVCollection values = new KVCollection();
        values.put(fieldName, value);
        table.addRow(values);
        return table;
    }


}
