package com.zb.kl.kldtcommons.common;

import com.zb.kl.kldtcommons.common.exceptions.InvalidRequestException;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;

public final class RESTAPIConstants {

    public static final String UTF8_ENCODING = "UTF-8";
    public static final String PROTOCOL_HTTP = "http";
    public static final String PROTOCOL_HTTPS = "https";
    public static final String PROTOCOL_TCP = "tcp";
    public static final String PROTOCOL_SSL = "ssl";
    public static final String PROTOCOL_FTP = "ftp";
    public static final String PROTOCOL_SFTP = "sftp";
    public static final String PROTOCOL_WS = "ws";
    public static final String PROTOCOL_WSS = "wss";
    public static final String FORM_LOGIN = "FormLogin";
    public static final String CONFIRM_PATH = "confirm";
    public static final String RESET_PATH = "reset";
    public static final String WEBAPP_PATH_DELIMITER = "/";
    public static final String WEBAPP_SCHEME_DELIMITER = "//";
    public static final String QUERY_DELIMITER = "?";
    public static final String PARAMETER_DELIMITER = "&";
    public static final String PARAMETER_VALUE_DELIMITER = "=";
    public static final String LOGIN_JSP_SUFFIX = ".login";
    public static final String PARAM_METHOD = "method";
    public static final String PARAM_MAXITEMS = "maxItems";
    public static final String PARAM_SEARCHTAGS = "searchTags";
    public static final String PARAM_SEARCHEXTRAINFOS = "searchExtraInfos";
    public static final String PARAM_NAMEMASK = "nameMask";
    public static final String PARAM_METADATA = "metadata";
    public static final String PARAM_ENTITYTYPE = "entityType";
    public static final String PARAM_ENTITYNAME = "entityName";
    public static final String PARAM_THINGNAME = "Thing";
    public static final String PARAM_CHARACTERISTIC = "characteristic";
    public static final String PARAM_TARGET = "target";
    public static final String PARAM_APIMETHOD = "apiMethod";
    public static final String PARAM_WITHPERMISSIONS = "withPermissions";
    public static final String PARAM_POSTPARAMETER = "postParameter";
    public static final String PARAM_TWSR = "_twsr";
    public static final String ORGANIZATION_NAME = "OrganizationName";
    public static final String LOCALHOST_STRING = "localhost";
    public static final String LOCALHOST_IPV4 = "127.0.0.1";
    public static final int SESSION_FOREVER = -1;
    public static final int SESSION_DEFAULT_TIMEOUT = 30;
    public static final String DT_SESSIONID = "TWORXSESSIONID";
    public static final String DT_JSESSIONID = "JSESSIONID";
    public static final String HEADER_AUTHENTICATE_CHALLENGE = "WWW-Authenticate";
    public static final String HEADER_AUTHENTICATE_CHALLENGE_BASIC_REALM = "Basic realm=Dt";
    public static final String HEADER_AUTHORIZATION = "Authorization";
    public static final String HEADER_AUTHORIZATION_BASIC = "Basic";
    public static final String HEADER_AUTHORIZATION_MOBILE = "Mobile";
    public static final String HEADER_DT_MOBILE_TOKEN = "dt-mobile-token";
    public static final String HEADER_MOBILE_AUTH_REQUIRED = "auth-required";
    public static final String HEADER_X_FORWARDED_FOR1 = "x-forwarded-for";
    public static final String HEADER_X_FORWARDED_FOR2 = "X_FORWARDED_FOR";
    public static final String HEADER_COOKIE = "cookie";
    public static final String HEADER_IF_NONE_MATCH = "if-none-match";
    public static final String HEADER_IF_RANGE = "if-range";
    public static final String HEADER_CONTENT_DISPOSITION = "Content-Disposition";
    public static final String PARAM_AUTHTYPE = "authType";
    public static final String PARAM_USERID = "userid";
    public static final String PARAM_USERNAME = "userName";
    public static final String PARAM_PASSWORD = "password";
    public static final String PARAM_APPKEY = "appKey";
    public static final String PARAM_USE_SESSION = "x-dt-session";
    public static final String PARAM_IF_MODIFIED_SINCE = "If-Modified-Since";
    public static final String PARAM_IF_UNMODIFIED_SINCE = "If-Unmodified-Since";
    public static final String PARAM_LAST_MODIFIED = "Last-Modified";
    public static final String PARAM_REASON = "reason";
    public static final String PARAM_EXPIRES = "Expires";
    public static final String ACTION_LOGIN = "action-login";
    public static final String ACTION_CONFIRM = "action-confirm-creds";
    public static final String ACTION_CHANGE_PASSWORD = "action-change-password";
    public static final String ACTION_LOGOUT = "Services/Logout";
    public static final String DT_LOGIN_PAGE = "DtLogin.jsp";
    public static final String DT_MAIN_PAGE = "DtMain.html";
    public static final String DT_CHANGEPASSWORD_PAGE = "DtChangePassword.jsp";
    public static final String DT_FORM_USERNAME = "dt-form-userid";
    public static final String DT_FORM_PASSWORD = "dt-form-password";
    public static final String DT_FORM_FIRSTNAME = "dt-form-firstname";
    public static final String DT_FORM_LASTNAME = "dt-form-lastname";
    public static final String DT_FORM_EMAIL = "dt-form-email";
    public static final String DT_FORM_CURRENT_PASSWORD = "dt-form-current-password";
    public static final String DT_FORM_NEW_PASSWORD = "dt-form-new-password";
    public static final String DT_FORM_NEW_PASSWORD_CONFIRM = "dt-form-new-password-confirm";
    public static final String DT_FORM_ORIGINAL_URI_FIELD = "originalURI";
    public static final String DT_LOGIN_ERROR_MESSAGE = "loginErrorMessage";
    public static final String DT_PASSWORD_CHANGE_MESSAGE = "changePasswordResponseMessage";
    public static final String DT_HOME_URI = "/Dt/Home";
    public static final String LAST_ORGANIZATION_COOKIE_NAME = "LAST_FORM_ORGANIZATION";
    public static final String INTERNAL_ERROR_MESSAGE = "Internal Error";
    public static final String MESSAGE_FIELD_NAME = "message";
    public static final String SUCCESS_MESSAGE = "Success";
    public static final String MIME_TYPE_XML = "text/xml";
    public static final String MIME_TYPE_HTML = "text/html";
    public static final String MIME_TYPE_ATOM = "application/atom+xml";
    public static final String MIME_TYPE_RSS = "application/rss+xml";
    public static final String MIME_TYPE_JSON = "application/json";
    public static final String MIME_TYPE_JSONCOMPRESSED = "application/json-compressed";
    public static final String MIME_TYPE_CSV = "text/csv";
    public static final String MIME_TYPE_FORMENCODED = "application/x-www-form-urlencoded";
    public static final String MIME_TYPE_FORMDATA = "multipart/form-data";
    public static final String MIME_TYPE_SVG = "image/svg+xml";
    public static final String MIME_TYPE_PNG = "image/png";
    public static final String MIME_TYPE_ZIP = "application/zip";
    public static final String MIME_TYPE_JPG = "image/jpeg";
    public static final String MIME_TYPE_GIF = "image/gif";
    public static final String MIME_TYPE_BMP = "image/bmp";
    public static final String MIME_TYPE_WINDOWS_ICON = "image/vnd.microsoft.icon";
    public static final String MIME_TYPE_PDF = "application/pdf";
    public static final String MIME_TYPE_UNKNOWNIMAGE = "image/unknown";
    public static final String MIME_TYPE_BINARY = "application/binary";
    public static final String MIME_TYPE_OCTETSTREAM = "application/octet-stream";
    public static final String MIME_TYPE_TEXT = "text/plain";
    public static final String MIME_TYPE_APP_XML = "application/xml";
    public static final String DEFAULT_CONTENT_TYPE = "text/html";
    public static final String DEFAULT_ACCEPT_TYPE = "text/html";
    public static final Set<String> SUPPORTED_CONTENT_TYPES = new HashSet<>();
    public static final Set<String> SUPPORTED_ACCEPT_TYPES = new HashSet<>();
    public static final Set<String> SUPPORTED_IMAGE_TYPES = new HashSet<>();
    public static final Set<String> SUPPORTED_MEDIA_ENTITY_CONTENT_TYPES = new HashSet<>();
    public static final String CONTENT_TYPE = "Content-Type";
    public static final String CONTENT_LENGTH = "Content-Length";
    public static final String ACCEPT_HEADER = "Accept";
    public static final int DEFAULT_ITEM_COUNT = 500;
    public static final int DEFAULT_SEARCH_ITEM_COUNT = 100000;
    public static final int DEFAULT_FEED_ITEM_COUNT = 20;
    public static final int DEFAULT_TIMEOUT = 60;
    public static final String AVATAR_CHARACTERISTIC = "Avatar";
    public static final String PREVIEW_CHARACTERISTIC = "Preview";
    public static final String DEFINITION_CHARACTERISTIC = "Definition";
    public static final String METADATA_CHARACTERISTIC = "Metadata";
    public static final String METADATAWITHPERMISSIONS_CHARACTERISTIC = "MetadataWithPermissions";
    public static final String INSTANCEMETADATA_CHARACTERISTIC = "InstanceMetadata";
    public static final String INSTANCEMETADATAWITHPERMISSIONS_CHARACTERISTIC = "InstanceMetadataWithPermissions";
    public static final String INSTANCESERVICEDEFINITIONS_CHARACTERISTIC = "InstanceServiceDefinitions";
    public static final String INSTANCEPROPERTYDEFINITIONS_CHARACTERISTIC = "InstancePropertyDefinitions";
    public static final String INSTANCEEVENTDEFINITIONS_CHARACTERISTIC = "InstanceEventDefinitions";
    public static final String FUNCTIONDEFINITIONS_CHARACTERISTIC = "FunctionDefinitions";
    public static final String IMPLEMENTINGTHINGS_CHARACTERISTIC = "ImplementingThings";
    public static final String IMPLEMENTINGTHINGSWITHDATA_CHARACTERISTIC = "ImplementingThingsWithData";
    public static final String SUMMARY_CHARACTERISTIC = "Summary";
    public static final String DESIGNTIMEPERMISSIONCHECK_CHARACTERISTIC = "DesignTimePermissionCheck";
    public static final String VISIBILITYPERMISSIONCHECK_CHARACTERISTIC = "VisibilityPermissionCheck";
    public static final String RELATIVE_PATH_STRING = "..";
    public static final String TRACE_PARAMETER = "__trace__";
    public static final char NL_CHARACTER = '\n';
    public static final char CR_CHARACTER = '\r';
    public static final char HTML_TAG_START_CHARACTER = '<';

    static {
        SUPPORTED_ACCEPT_TYPES.add(MIME_TYPE_HTML);
        SUPPORTED_ACCEPT_TYPES.add(MIME_TYPE_XML);
        SUPPORTED_ACCEPT_TYPES.add(MIME_TYPE_JSON);
        SUPPORTED_ACCEPT_TYPES.add(MIME_TYPE_JSONCOMPRESSED);
        SUPPORTED_ACCEPT_TYPES.add(MIME_TYPE_CSV);
        SUPPORTED_ACCEPT_TYPES.add(MIME_TYPE_BINARY);
        SUPPORTED_ACCEPT_TYPES.add(MIME_TYPE_OCTETSTREAM);
        SUPPORTED_CONTENT_TYPES.add(MIME_TYPE_HTML);
        SUPPORTED_CONTENT_TYPES.add(MIME_TYPE_FORMENCODED);
        SUPPORTED_CONTENT_TYPES.add(MIME_TYPE_XML);
        SUPPORTED_CONTENT_TYPES.add(MIME_TYPE_JSON);
        SUPPORTED_CONTENT_TYPES.add(MIME_TYPE_JSONCOMPRESSED);
        SUPPORTED_CONTENT_TYPES.add(MIME_TYPE_BINARY);
        SUPPORTED_CONTENT_TYPES.add(MIME_TYPE_OCTETSTREAM);
        SUPPORTED_IMAGE_TYPES.add(MIME_TYPE_SVG);
        SUPPORTED_IMAGE_TYPES.add(MIME_TYPE_PNG);
        SUPPORTED_IMAGE_TYPES.add(MIME_TYPE_GIF);
        SUPPORTED_IMAGE_TYPES.add(MIME_TYPE_BMP);
        SUPPORTED_IMAGE_TYPES.add(MIME_TYPE_JPG);
        SUPPORTED_IMAGE_TYPES.add(MIME_TYPE_PDF);
        SUPPORTED_IMAGE_TYPES.add(MIME_TYPE_WINDOWS_ICON);
        SUPPORTED_MEDIA_ENTITY_CONTENT_TYPES.add(MIME_TYPE_SVG);
        SUPPORTED_MEDIA_ENTITY_CONTENT_TYPES.add(MIME_TYPE_PNG);
        SUPPORTED_MEDIA_ENTITY_CONTENT_TYPES.add(MIME_TYPE_GIF);
        SUPPORTED_MEDIA_ENTITY_CONTENT_TYPES.add(MIME_TYPE_BMP);
        SUPPORTED_MEDIA_ENTITY_CONTENT_TYPES.add(MIME_TYPE_JPG);
        SUPPORTED_MEDIA_ENTITY_CONTENT_TYPES.add(MIME_TYPE_PDF);
        SUPPORTED_MEDIA_ENTITY_CONTENT_TYPES.add(MIME_TYPE_WINDOWS_ICON);
    }

    private RESTAPIConstants() {
    }

    public static boolean isRequest(byte code) {
        return code > 0 && code <= 21;
    }

    public static boolean isResponse(byte code) {
        return !RESTAPIConstants.isRequest(code);
    }

    public static Charset getUTF8Charset() {
        return StandardCharsets.UTF_8;
    }

    public static void checkResponseString(String value) throws InvalidRequestException {
        if (value == null) {
            return;
        }
        if (value.indexOf(10) >= 0 || value.indexOf(13) >= 0 || value.indexOf(60) >= 0) {
            throw new InvalidRequestException("Illegal Content", StatusCode.STATUS_FORBIDDEN);
        }
    }

    public static void checkPath(String value) throws InvalidRequestException {
        if (value == null) {
            return;
        }
        if (value.indexOf(RELATIVE_PATH_STRING) >= 0) {
            throw new InvalidRequestException("Illegal Path - Relative URLs not permitted", StatusCode.STATUS_FORBIDDEN);
        }
    }

    public static Method getMethod(String method) {
        return Method.valueOf(method.toUpperCase());
    }

    public static String getMethodName(byte method) {
        return Method.fromCode(method).name();
    }

    public static String getSupportedContentType(String type) {
        String convertedType = type.toLowerCase();
        if (SUPPORTED_CONTENT_TYPES.contains(convertedType)) {
            return convertedType;
        }
        return null;
    }

    public static boolean isImageType(String type) {
        return SUPPORTED_IMAGE_TYPES.contains(type.toLowerCase());
    }

    public static boolean isMediaEntityType(String type) {
        return SUPPORTED_MEDIA_ENTITY_CONTENT_TYPES.contains(type.toLowerCase());
    }

    public static String getSupportedAcceptType(String type) {
        String convertedType = type.toLowerCase();
        if (SUPPORTED_ACCEPT_TYPES.contains(convertedType)) {
            return convertedType;
        }
        return null;
    }

    public static String buildBaseURL(String servletName) {
        StringBuilder sbURL = new StringBuilder();
        sbURL.append(WEBAPP_PATH_DELIMITER);
        sbURL.append(WEBAPP_PATH_DELIMITER);
        if (servletName != null) {
            sbURL.append(servletName);
            sbURL.append(WEBAPP_PATH_DELIMITER);
        }
        return sbURL.toString();
    }

    public static String[] splitURI(String uri) {
        return uri.split(WEBAPP_PATH_DELIMITER);
    }

    public static String[] splitURL(String requestURI, String servletName) {
        String[] urlParts = null;
        if (requestURI.endsWith(WEBAPP_PATH_DELIMITER)) {
            requestURI = requestURI.substring(0, requestURI.length() - 1);
        }
        urlParts = requestURI.substring(requestURI.indexOf(servletName) + servletName.length()).split(WEBAPP_PATH_DELIMITER);
        return urlParts;
    }

    public static String createURI(String entityType, String entityName, String characteristic, String target) {
        StringBuilder sbURI = new StringBuilder();
        sbURI.append(WEBAPP_PATH_DELIMITER);
        sbURI.append(WEBAPP_PATH_DELIMITER);
        sbURI.append(entityType);
        if (entityName != null) {
            sbURI.append(WEBAPP_PATH_DELIMITER);
            sbURI.append(entityName);
            if (characteristic != null) {
                sbURI.append(WEBAPP_PATH_DELIMITER);
                sbURI.append(characteristic);
                if (target != null) {
                    sbURI.append(WEBAPP_PATH_DELIMITER);
                    sbURI.append(target);
                }
            }
        }
        return sbURI.toString();
    }

    public static boolean isOK(int statusCode) {
        return statusCode >= 200 && statusCode < 300;
    }

    public static boolean isError(int statusCode) {
        return !RESTAPIConstants.isOK(statusCode);
    }

    public enum StatusCode {
        STATUS_SUCCESS((short) 200, (byte) 64),
        STATUS_CREATED((short) 201, (byte) 65),
        STATUS_ACCEPTED((short) 202, (byte) 66),
        STATUS_NO_CONTENT((short) 204, (byte) 68),
        STATUS_PARTIAL_CONTENT((short) 206, (byte) 70),
        STATUS_MULTIPLE_CHOICES((short) 300, (byte) 96),
        STATUS_MOVED_PERMANENTLY((short) 301, (byte) 97),
        STATUS_FOUND((short) 302, (byte) 98),
        STATUS_SEE_OTHER((short) 303, (byte) 99),
        STATUS_NOT_MODIFIED((short) 304, (byte) 100),
        STATUS_USE_PROXY((short) 305, (byte) 101),
        STATUS_TEMPORARY_REDIRECT((short) 307, (byte) 103),
        STATUS_BAD_REQUEST((short) 400, (byte) -128),
        STATUS_UNAUTHORIZED((short) 401, (byte) -127),
        STATUS_PAYMENT_REQUIRED((short) 402, (byte) -126),
        STATUS_FORBIDDEN((short) 403, (byte) -125),
        STATUS_NOT_FOUND((short) 404, (byte) -124),
        STATUS_METHOD_NOT_ALLOWED((short) 405, (byte) -123),
        STATUS_NOT_ACCEPTABLE((short) 406, (byte) -122),
        STATUS_REQUEST_TIMEOUT((short) 408, (byte) -120),
        STATUS_CONFLICT((short) 409, (byte) -119),
        STATUS_I_AM_A_TEAPOT((short) 418, (byte) -110),
        STATUS_I_AM_BUZZED((short) 420, (byte) -108),
        STATUS_INTERNAL_ERROR((short) 500, (byte) -96),
        STATUS_INVALID_SESSION((short) 501, (byte) -95),
        STATUS_BAD_GATEWAY((short) 502, (byte) -94),
        STATUS_SERVICE_UNAVAILABLE((short) 503, (byte) -93),
        STATUS_GATEWAY_TIMEOUT((short) 504, (byte) -92),
        STATUS_NOT_IMPLEMENTED((short) 505, (byte) -91),
        STATUS_COMM_ERROR((short) 700, (byte) -32),
        STATUS_SERVER_REFUSED((short) 701, (byte) -31),
        STATUS_SERVER_UNAVAILABLE((short) 702, (byte) -30),
        STATUS_COMM_TIMEOUT((short) 703, (byte) -29),
        STATUS_INVALID_PROTOCOL_VERSION((short) 704, (byte) -28);

        private final short _httpCode;
        private final byte _binaryCode;

        StatusCode(short httpCode, byte binaryCode) {
            this._httpCode = httpCode;
            this._binaryCode = binaryCode;
        }

        public static StatusCode fromHttpCode(short code) {
            for (StatusCode type : StatusCode.values()) {
                if (type.httpCode() != code) {
                    continue;
                }
                return type;
            }
            return null;
        }

        public static StatusCode fromBinaryCode(byte code) {
            for (StatusCode type : StatusCode.values()) {
                if (type.binaryCode() != code) {
                    continue;
                }
                return type;
            }
            return null;
        }

        public short httpCode() {
            return this._httpCode;
        }

        public byte binaryCode() {
            return this._binaryCode;
        }

        public boolean isError() {
            return this._httpCode >= 400;
        }

        public String getStatusMessage() {
            String rc = RESTAPIConstants.INTERNAL_ERROR_MESSAGE;
            StatusCode status = StatusCode.fromHttpCode(this._httpCode);
            switch (status) {
                case STATUS_SUCCESS:
                    rc = RESTAPIConstants.SUCCESS_MESSAGE;
                    break;
                case STATUS_CREATED:
                    rc = "Created";
                    break;
                case STATUS_ACCEPTED:
                    rc = "Accepted";
                    break;
                case STATUS_NO_CONTENT:
                    rc = "No Content";
                    break;
                case STATUS_PARTIAL_CONTENT:
                    rc = "Partial Content";
                    break;
                case STATUS_MULTIPLE_CHOICES:
                    rc = "Multiple Choices";
                    break;
                case STATUS_MOVED_PERMANENTLY:
                    rc = "Moved Permanently";
                    break;
                case STATUS_FOUND:
                    rc = "Found";
                    break;
                case STATUS_SEE_OTHER:
                    rc = "See Other";
                    break;
                case STATUS_NOT_MODIFIED:
                    rc = "Not Modified";
                    break;
                case STATUS_USE_PROXY:
                    rc = "Use Proxy";
                    break;
                case STATUS_TEMPORARY_REDIRECT:
                    rc = "Temporary Redirect";
                    break;
                case STATUS_BAD_REQUEST:
                    rc = "Bad Request";
                    break;
                case STATUS_UNAUTHORIZED:
                    rc = "Unauthorized";
                    break;
                case STATUS_PAYMENT_REQUIRED:
                    rc = "Payment Required";
                    break;
                case STATUS_FORBIDDEN:
                    rc = "Forbidden";
                    break;
                case STATUS_NOT_FOUND:
                    rc = "Not Found";
                    break;
                case STATUS_METHOD_NOT_ALLOWED:
                    rc = "Not Allowed";
                    break;
                case STATUS_NOT_ACCEPTABLE:
                    rc = "Not Acceptable";
                    break;
                case STATUS_REQUEST_TIMEOUT:
                    rc = "Request Timeout";
                    break;
                case STATUS_CONFLICT:
                    rc = "Conflict";
                    break;
                case STATUS_I_AM_A_TEAPOT:
                    rc = "I Am A Teapot";
                    break;
                case STATUS_I_AM_BUZZED:
                    rc = "I Am Buzzed";
                    break;
                case STATUS_INTERNAL_ERROR:
                    rc = RESTAPIConstants.INTERNAL_ERROR_MESSAGE;
                    break;
                case STATUS_INVALID_SESSION:
                    rc = "Invalid Session";
                    break;
                case STATUS_BAD_GATEWAY:
                    rc = "Bad Gateway";
                    break;
                case STATUS_SERVICE_UNAVAILABLE:
                    rc = "Service Unavailable";
                    break;
                case STATUS_GATEWAY_TIMEOUT:
                    rc = "Gateway Timeout";
                    break;
                case STATUS_NOT_IMPLEMENTED:
                    rc = "Not Implemented";
                    break;
                case STATUS_COMM_ERROR:
                    rc = "Comm Error";
                    break;
                case STATUS_SERVER_REFUSED:
                    rc = "Server Refused";
                    break;
                case STATUS_SERVER_UNAVAILABLE:
                    rc = "Server Unavailable";
                    break;
                case STATUS_COMM_TIMEOUT:
                    rc = "Comm Timeout";
                    break;
                case STATUS_INVALID_PROTOCOL_VERSION:
                    rc = "Invalid Protocol Version";
                    break;
                default:
                    break;
            }
            return rc;
        }
    }

    public enum Characteristic {
        UNKNOWN((byte) -1),
        CUSTOM((byte) 0),
        PROPERTIES((byte) 1),
        SERVICES((byte) 2),
        EVENTS((byte) 3),
        PROPERTIES_VTQ((byte) 4),
        CONFIGURATION_TABLES((byte) 5),
        CONTENT((byte) 6);

        private final byte _code;

        Characteristic(byte code) {
            this._code = code;
        }

        public static Characteristic fromCode(byte code) {
            for (Characteristic type : Characteristic.values()) {
                if (type.code() != code) {
                    continue;
                }
                return type;
            }
            return UNKNOWN;
        }

        public byte code() {
            return this._code;
        }
    }

    public enum FunctionType {
        NONE,
        LIST,
        QUERY,
        WRITE,
        CREATE,
        READ,
        UPDATE,
        DELETE,
        INVOKE

    }

    public enum Method {
        UNKNOWN((byte) 0),
        GET((byte) 1),
        PUT((byte) 2),
        POST((byte) 3),
        DELETE((byte) 4),
        BINDREQUEST((byte) 10),
        UNBINDREQUEST((byte) 11),
        AUTHREQUEST((byte) 20),
        CLEARAUTHREQUEST((byte) 21);

        private final byte _code;

        Method(byte code) {
            this._code = code;
        }

        public static Method fromCode(byte code) {

            for (Method type : Method.values()) {
                if (type.code() != code) {
                    continue;
                }

                return type;
            }

            return null;
        }

        public byte code() {
            return this._code;
        }

        public boolean isAPIRequest() {
            return this._code >= GET.code() && this._code <= DELETE.code();
        }

        public boolean isBindRequest() {
            return this._code == BINDREQUEST.code() || this._code == UNBINDREQUEST.code();
        }

        public boolean isAuthRequest() {
            return this._code == AUTHREQUEST.code();
        }

        public boolean isClearAuthRequest() {
            return this._code == CLEARAUTHREQUEST.code();
        }
    }

}

