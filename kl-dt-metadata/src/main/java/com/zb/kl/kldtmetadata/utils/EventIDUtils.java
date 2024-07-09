package com.zb.kl.kldtmetadata.utils;

import com.zb.kl.kldtmetadata.types.ModelType;
import org.apache.commons.lang3.StringUtils;

/**
 *
 * @author wangxy
 * @since 2024-04-22
 */
public final class EventIDUtils {

    //ablityID:sourceType:sourceEntity:eventName
    private static final String EVENT_UID_HAVE_ABLITYID_FORMAT = "%s#%s#%s#%s";

    //sourceType:sourceEntity:eventName
    private static final String EVENT_UID_NO_ABLITYID_FORMAT = "%s#%s#%s";

    private EventIDUtils() {

    }

    public static String generateEventUid(String ablityID, ModelType sourceType,
                                          String sourceEntity, String eventName) throws Exception {

        if (null == sourceType || StringUtils.isBlank(sourceEntity)) {

            throw new IllegalArgumentException("The argument [sourceType] and [sourceEntity] cannot be null or empty when generating eventUid.");
        }

        if (StringUtils.isBlank(eventName)) {

            throw new IllegalArgumentException("The argument [eventName] can't be null or empty when generating eventUid.");
        }

        if (null == ablityID) {

            return String.format(EVENT_UID_NO_ABLITYID_FORMAT, sourceType.name(),
                    sourceEntity, eventName);
        }

        return String.format(EVENT_UID_HAVE_ABLITYID_FORMAT, ablityID, sourceType.name(),
                sourceEntity, eventName);
    }

}
