package com.zb.kl.kldtcommons.digital_system.definition;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.kldtcommons.enums.DbType;
import com.zb.kl.kldtcommons.metadata.DigitalSystemDefinition;
import com.zb.kl.kldtcommons.skeleton.BaseSkeleton;
import com.zb.kl.kldtcommons.types.ModelType;
import com.zb.kl.kldtcommons.types.OriginType;
import lombok.extern.slf4j.Slf4j;

/**
 * @author: guo hao
 * @date: 2024/1/31 17:34
 * @description: digital system
 */
@Slf4j
public abstract class DigitalSystem<T extends DigitalSystemConnParam>  extends BaseSkeleton {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    /**
     * 数字系统 code
     */
    private String digitalSystemCode;

    /**
     * 连接参数
     */
    private T connParam;

    /**
     * 初始化数字系统
     * @param connParam
     */
    public abstract void init(T connParam);

    /**
     * 校验连接状态
     * @return
     */
    public abstract boolean checkConnected();

    /**
     * 获取数字系统名称
     * @return
     */
    @Override
    public String getName() {
        return this.connParam.getName();
    }

    /**
     * 获取数字系统 db type
     * @return
     */
    public DbType getDbType() {
        return this.connParam.getDbType();
    }

    public T getConnParam() {
        return connParam;
    }

    public void setConnParam(T connParam) {
        this.connParam = connParam;
    }

    @Override
    public OriginType getOrigin() {
        return OriginType.Extension;
    }

    @Override
    public void initializeEntity() {

    }

    @Override
    public void initializeDigitalTwin() {

    }

    @Override
    public void startDigitalTwin() {

    }

    @Override
    public void offLineDigitalTwin() {

    }

    @Override
    public void stopDigitalTwin() {

    }

    @Override
    public void cleanupDigitalTwin() {

    }

    public String getDigitalSystemCode() {
        return digitalSystemCode;
    }

    public void setDigitalSystemCode(String digitalSystemCode) {
        this.digitalSystemCode = digitalSystemCode;
    }

    @Override
    public ModelType getModelType() {
        return ModelType.DigitalSystem;
    }

    public static DigitalSystem<DigitalSystemConnParam> fromDocument(DigitalSystemDefinition definition) {
        DigitalSystemData digitalSystemData = definition.getDigitalSystemData();
        String digitalSystemConnectionPath = digitalSystemData.getDigitalSystemConnectionPath();
        String digitalSystemPath = digitalSystemData.getDigitalSystemPath();

        if (StrUtil.isBlank(digitalSystemConnectionPath) || StrUtil.isBlank(digitalSystemPath)){
            log.error("digitalSystem class or connection class not be blank !");

            return null;
        }

        try {
            Class<? extends DigitalSystemConnParam> connectionClazz = Class.forName(digitalSystemConnectionPath).asSubclass(DigitalSystemConnParam.class);
            DigitalSystemConnParam digitalSystemConnection = OBJECT_MAPPER.convertValue(definition.getDigitalSystemConnParam(), connectionClazz);

            Class<? extends DigitalSystem> digitalSystemClazz = Class.forName(digitalSystemPath).asSubclass(DigitalSystem.class);
            DigitalSystem digitalSystem = digitalSystemClazz.newInstance();

            digitalSystem.setConnParam(digitalSystemConnection);
            digitalSystem.init(digitalSystemConnection);
            digitalSystem.setDigitalSystemCode(digitalSystemData.getDigitalSystemCode());
            digitalSystem.setId(digitalSystemData.getId());

            return digitalSystem;
        } catch (ClassNotFoundException e) {
            log.error("Class forName error !", e);

            return null;
        } catch (InstantiationException | IllegalAccessException e) {
            log.error("Class new instance error !", e);

            return null;
        }
    }

}
