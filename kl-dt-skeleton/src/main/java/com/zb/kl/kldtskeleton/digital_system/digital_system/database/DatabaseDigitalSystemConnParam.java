package com.zb.kl.kldtskeleton.digital_system.digital_system.database;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystemConnParam;
import com.zb.kl.kldtskeleton.digital_system.enums.StringEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import java.io.Serial;
import java.util.Map;

/**
 * database custom connection param
 *
 * @author qianyue
 * @since 2024-05-20
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ToString(callSuper = true)
public class DatabaseDigitalSystemConnParam extends DigitalSystemConnParam {

    @Serial
    private static final long serialVersionUID = 5053539047723201728L;

    private static final Log logger = LogFactory.getLog(DatabaseDigitalSystemConnParam.class);

    private String user;

    private String password;

    private String address;

    private String database;

    private String jdbcUrl;

    private String driverClassName;

    private String validationQuery;

    @Override
    public void init() {
        String connectionParams;
        if (StringUtils.hasText(connectionParams = this.getConnectionParams())) {
            ObjectMapper mapper = new ObjectMapper();
            try {
                Map<String, Object> map = mapper.readValue(connectionParams, new TypeReference<>() {
                });

                Object value;
                if (!ObjectUtils.isEmpty(value = map.get(StringEnum.USER.getCode()))) {
                    this.user = value.toString();
                }

                if (!ObjectUtils.isEmpty(value = map.get(StringEnum.PASSWORD.getCode()))) {
                    this.password = value.toString();
                }

                if (!ObjectUtils.isEmpty(value = map.get(StringEnum.ADDRESS.getCode()))) {
                    this.address = value.toString();
                }

                if (!ObjectUtils.isEmpty(value = map.get(StringEnum.DATABASE.getCode()))) {
                    this.database = value.toString();
                }

                if (!ObjectUtils.isEmpty(value = map.get(StringEnum.JDBC_URL.getCode()))) {
                    this.jdbcUrl = value.toString();
                }

                if (!ObjectUtils.isEmpty(value = map.get(StringEnum.DRIVER_CLASS_NAME.getCode()))) {
                    this.driverClassName = value.toString();
                }

                if (!ObjectUtils.isEmpty(value = map.get(StringEnum.VALIDATION_QUERY.getCode()))) {
                    this.validationQuery = value.toString();
                }

            } catch (Exception e) {
                logger.error(String.format("Failed to parse connection-param [%s]", connectionParams), e);
            }
        }
    }
}
