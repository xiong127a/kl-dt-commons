package com.zb.kl.kldtmetadata.utils;

import com.zb.kl.kldtmetadata.types.ModelType;
import org.apache.commons.lang3.StringUtils;

/**
 *
 * @author wangxy
 * @since 2024-04-22
 */
public final class EventIDUtils {

    //ablityID:sourceType:sourceCode:sourceEntityCode:eventName
    private static final String EVENT_UID_HAVE_ABILITYID_FORMAT = "%s#%s#%s#%s#%s";

    //sourceType:sourceEntity:sourceEntityCode:eventName
    private static final String EVENT_UID_NO_ABILITYID_FORMAT = "%s#%s#%s#%s";

    private EventIDUtils() {

    }

    public static String generateEventUid(String abilityID, ModelType sourceType,
                                          String sourceCode, String sourceEntityCode,  String eventName) throws Exception {

        if (null == sourceType || StringUtils.isBlank(sourceCode)) {

            throw new IllegalArgumentException("The argument [sourceType] and [sourceEntity] cannot be null or empty when generating eventUid.");
        }

        if (StringUtils.isBlank(eventName)) {

            throw new IllegalArgumentException("The argument [eventName] can't be null or empty when generating eventUid.");
        }

        if (null == abilityID) {

            return String.format(EVENT_UID_NO_ABILITYID_FORMAT, sourceType.name(),
                    sourceCode, sourceEntityCode, eventName);
        }

        return String.format(EVENT_UID_HAVE_ABILITYID_FORMAT, abilityID, sourceType.name(),
                sourceCode, sourceEntityCode, eventName);
    }

}
