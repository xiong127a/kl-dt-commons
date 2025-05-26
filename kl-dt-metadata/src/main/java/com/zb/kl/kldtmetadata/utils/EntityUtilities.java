package com.zb.kl.kldtmetadata.utils;

import com.zb.kl.kldtcommons.common.RESTAPIConstants;
import com.zb.kl.kldtcommons.common.exceptions.InvalidRequestException;
import com.zb.kl.kldtmetadata.metadata.TwinningDefinition;
import org.apache.commons.lang3.StringUtils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class EntityUtilities {

    private static final Pattern LEGAL_ENTITY_PATTERN = Pattern.compile("^[a-zA-Z0-9_\\.]{1,}$");
    private static final Pattern LEGAL_MEMBER_PATTERN = Pattern.compile("^[a-zA-Z][a-zA-Z0-9_]*$");

    private static final int MAXIMUM_ENTITY_NAME_LENGTH = 255;

    public static void validateEntityName(String name) throws InvalidRequestException {
        validateEntityName(name, LEGAL_ENTITY_PATTERN, true);
    }

    private static void validateEntityName(String name, Pattern pattern, boolean checkLength) throws InvalidRequestException {
        if (StringUtils.isBlank(name)) {
            throw new InvalidRequestException("An Entity Name Must Be Provided", RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
        }
        // 注意：此处同JavaScriptScopeBuilder.THIZ
        if (name.equalsIgnoreCase("thiz")) {
            throw new InvalidRequestException("Invalid Entity Name: (thiz) Is A Reserved Name", RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
        }

        if (checkLength && name.length() > MAXIMUM_ENTITY_NAME_LENGTH) {
            throw new InvalidRequestException("Invalid Entity Name length " + name.length() + " exceeds the maximum allowable length of "
                    + MAXIMUM_ENTITY_NAME_LENGTH + ". name = " + name, RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
        }

        Matcher matches = pattern.matcher(name);
   /* if (!matches.find()) {
      throw new InvalidRequestException("Invalid character in the Entity Name. name = " + name, RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
    }*/

        if (!name.equals(name.trim())) {
            throw new InvalidRequestException("Leading or trailing whitespace is not permitted. name = " + name, RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
        }
    }

    private static void validateMemberName(String name, Pattern pattern, boolean checkLength) throws InvalidRequestException {
        if (StringUtils.isBlank(name)) {
            throw new InvalidRequestException("An Member Name Must Be Provided", RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
        }

        if (checkLength && name.length() > MAXIMUM_ENTITY_NAME_LENGTH) {
            throw new InvalidRequestException("Invalid Member Name length " + name.length() + " exceeds the maximum allowable length of "
                    + MAXIMUM_ENTITY_NAME_LENGTH + ". name = " + name, RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
        }

        Matcher matches = pattern.matcher(name);
        if (!matches.find()) {
            throw new InvalidRequestException("Invalid character in the Member Name. name = " + name, RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
        }

        if (!name.equals(name.trim())) {
            throw new InvalidRequestException("Leading or trailing whitespace is not permitted. name = " + name, RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
        }
    }

    public static void validateMemberName(String name) throws InvalidRequestException {
        validateMemberName(name, LEGAL_MEMBER_PATTERN, true);
    }


    /**
     * 判断是否是组织本体
     * @return
     */
    public static boolean isOrganization(TwinningDefinition twinDef) {
        String lineages = twinDef.getLineages(); //获取当前组织的血缘关系
        if (StringUtils.isBlank(lineages)) {
            return false;
        }

        return StringUtils.contains(lineages, "DT_organization");
    }
}
