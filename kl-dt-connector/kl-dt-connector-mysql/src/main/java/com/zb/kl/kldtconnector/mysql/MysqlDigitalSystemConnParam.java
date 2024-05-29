package com.zb.kl.kldtconnector.mysql;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.kldtcommons.digital_system.definition.DigitalSystemConnParam;
import com.zb.kl.kldtcommons.digital_system.digital_system.database.DatabaseCustomParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import java.io.Serial;

/**
 * Mysql数字系统连接信息
 *
 * @author qianyue
 * @since 2024-05-20
 */
@Slf4j
public class MysqlDigitalSystemConnParam extends DigitalSystemConnParam {

    @Serial
    private static final long serialVersionUID = -4590514814950301041L;

    private DatabaseCustomParam customParam;

    @Override
    protected void init() {
        log.info("init mysql digital-system-connection-param.");

        String connectionParams;
        if (StringUtils.hasText(connectionParams = this.getConnectionParams())) {
            ObjectMapper mapper = new ObjectMapper();
            try {
                customParam = mapper.readValue(connectionParams, new TypeReference<DatabaseCustomParam>() {});
            } catch (Exception e) {
                log.error("Failed to parse connection-params [" + connectionParams + "]", e);
            }
        }
    }

    public DatabaseCustomParam getCustomParam() {
        return customParam;
    }
}
