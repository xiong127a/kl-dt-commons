package com.zb.kl.kldtcommons.common.exceptions;

import com.zb.kl.kldtcommons.common.RESTAPIConstants;

public class InvalidRequestException extends GenericHTTPException {

    public InvalidRequestException(String message, String webStatusMessage, RESTAPIConstants.StatusCode statusCode) {
        super(message, webStatusMessage, statusCode);
    }

    public InvalidRequestException(String message, RESTAPIConstants.StatusCode statusCode) {
        super(message, statusCode);
    }

    public InvalidRequestException(String message, String webStatusMessage, RESTAPIConstants.StatusCode statusCode, Throwable cause) {
        super(message, webStatusMessage, statusCode, cause);
    }

    public InvalidRequestException(String message, RESTAPIConstants.StatusCode statusCode, Throwable cause) {
        super(message, statusCode, cause);
    }
}

