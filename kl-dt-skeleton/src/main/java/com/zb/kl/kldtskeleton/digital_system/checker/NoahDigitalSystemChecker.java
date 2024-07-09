package com.zb.kl.kldtskeleton.digital_system.checker;

import com.zb.kl.kldtskeleton.digital_system.definition.ConnectionParam;
import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtcommons.enums.DbType;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * @author: guo hao
 * @date: 2024/2/27 11:37
 * @description: noah digital system checker
 */
public class NoahDigitalSystemChecker extends AbstractDigitalSystemChecker {

    private static final String ADDRESS = "address";

    private static final String PROTOCOL = "protocol";

    private static final String SYSTEM_KEY = "systemKey";

    @Override
    public boolean checkOther(ConnectionParam entity) {
        Map<String, Object> other;
        if (CollectionUtils.isEmpty(other = entity.getOther())) {
            return true;
        }

        return !ObjectUtils.isEmpty(other.get(SYSTEM_KEY)) && !ObjectUtils.isEmpty(other.get(PROTOCOL));
    }

    @Override
    public Map<String, Object> generateConnectParam(ConnectionParam entity) {
        Map<String, Object> other;
        if (CollectionUtils.isEmpty(other = entity.getOther())) {
            return Collections.emptyMap();
        }

        StringBuilder address = new StringBuilder(other.get(PROTOCOL).toString());
        address.append(Constant.SIGN_0)
                .append(Constant.SIGN_1);
        if (StringUtils.hasText(entity.getHost()) && !ObjectUtils.isEmpty(entity.getPort())) {
            address.append(entity.getHost())
                    .append(Constant.SIGN_0)
                    .append(entity.getPort());
        } else {
            address.append(entity.getHost());
        }

        Map<String, Object> map = new HashMap<>();
        map.put(ADDRESS, address);
        map.put(SYSTEM_KEY, other.get(SYSTEM_KEY));

        return map;
    }

    @Override
    public DbType getDigitalSystemType() {
        return DbType.NOAH;
    }

    @Override
    public DigitalSystemChecker createChecker() {
        return new NoahDigitalSystemChecker();
    }
}
