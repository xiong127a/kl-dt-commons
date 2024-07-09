package com.zb.kl.kldtconnector.dameng;

import com.zb.kl.kldtskeleton.digital_system.digital_system.database.AbstractDatabaseServer;
import com.zb.kl.kldtskeleton.digital_system.digital_system.database.DatabaseDigitalSystemConnParam;
import com.zb.kl.kldtskeleton.digital_system.enums.IntegerEnum;
import com.zb.kl.kldtskeleton.digital_system.enums.StringEnum;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;

/**
 * @author: guo hao
 * @date: 2024/5/29 15:02
 * @description: dameng database server
 */
public class DamengDatabaseServer extends AbstractDatabaseServer {

    private static final Log logger = LogFactory.getLog(DamengDatabaseServer.class);

    public DamengDatabaseServer(DatabaseDigitalSystemConnParam customParam) {
        super(customParam);
    }

    @Override
    protected String buildJdbcUrl() {
        return this.customParam.getAddress();
    }

    @Override
    protected String buildSql(String tableName, String columns, List<Map<String, Object>> conditions) {
        StringBuilder sql = new StringBuilder(StringEnum.SELECT.getCode());
        sql.append(columns)
                .append(StringEnum.FROM.getCode())
                .append(StringEnum.SIGN_10.getCode())
                .append(this.customParam.getDatabase())
                .append(StringEnum.SIGN_10.getCode())
                .append(StringEnum.SIGN_12.getCode())
                .append(tableName)
                .append(StringEnum.WHERE.getCode())
                .append(StringEnum.DEFAULT_CONDITION.getCode());

        Object column, value, type, condition;
        for (Map<String, Object> map : conditions) {
            if (CollectionUtils.isEmpty(map)) {
                continue;
            }

            if (ObjectUtils.isEmpty(column = map.get(StringEnum.CONDITION_COLUMN.getCode()))
                    || ObjectUtils.isEmpty(type = map.get(StringEnum.CONDITION_TYPE.getCode()))) {
                continue;
            }

            if (IntegerEnum.CONDITION_TYPE_1.getCode() == type
                    && !ObjectUtils.isEmpty(value = map.get(StringEnum.CONDITION_VALUE.getCode()))
                    && !ObjectUtils.isEmpty(condition = map.get(StringEnum.CONDITION_CONDITION.getCode()))) {
                sql.append(StringEnum.AND.getCode())
                        .append(column)
                        .append(StringEnum.SIGN_7.getCode())
                        .append(condition)
                        .append(StringEnum.SIGN_3.getCode())
                        .append(value)
                        .append(StringEnum.SIGN_4.getCode());
            }

            if (IntegerEnum.CONDITION_TYPE_2.getCode() == type
                    && !ObjectUtils.isEmpty(value = map.get(StringEnum.CONDITION_VALUE.getCode()))
                    && !ObjectUtils.isEmpty(condition = map.get(StringEnum.CONDITION_CONDITION.getCode()))) {

                StringBuilder tempCondition = new StringBuilder();

                String[] values = value.toString().split(StringEnum.SIGN_2.getName());
                for (String s : values) {
                    if (!StringUtils.hasText(s)) {
                        continue;
                    }

                    tempCondition.append(StringEnum.SIGN_3.getCode())
                            .append(s)
                            .append(StringEnum.SIGN_4.getCode())
                            .append(StringEnum.SIGN_2.getCode());
                }

                if (tempCondition.length() > 0) {
                    sql.append(StringEnum.AND.getCode())
                            .append(column)
                            .append(condition)
                            .append(StringEnum.SIGN_5.getCode())
                            .append(tempCondition)
                            .append(StringEnum.SIGN_6);
                }
            }

            if (IntegerEnum.CONDITION_TYPE_3.getCode() == type
                    && !ObjectUtils.isEmpty(value = map.get(StringEnum.CONDITION_VALUE.getCode()))) {

                String[] values = value.toString().split(StringEnum.SIGN_2.getName());
                if (values.length != 2) {
                    continue;
                }

                if (!StringUtils.hasText(values[0]) || !StringUtils.hasText(values[1])) {
                    continue;
                }

                sql.append(StringEnum.AND.getCode())
                        .append(column)
                        .append(StringEnum.BETWEEN.getCode())
                        .append(StringEnum.SIGN_3.getCode())
                        .append(values[0])
                        .append(StringEnum.SIGN_4.getCode())
                        .append(StringEnum.AND.getCode())
                        .append(StringEnum.SIGN_3.getCode())
                        .append(values[1])
                        .append(StringEnum.SIGN_4.getCode());
            }

            if (IntegerEnum.CONDITION_TYPE_4.getCode() == type
                    && !ObjectUtils.isEmpty(condition = map.get(StringEnum.CONDITION_CONDITION.getCode()))) {
                sql.append(StringEnum.AND.getCode())
                        .append(column)
                        .append(condition);
            }
        }

        return sql.toString();
    }

}
