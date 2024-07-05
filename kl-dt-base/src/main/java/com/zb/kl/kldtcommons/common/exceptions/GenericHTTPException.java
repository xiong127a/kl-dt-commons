package com.zb.kl.kldtcommons.common.exceptions;

import com.zb.kl.kldtcommons.common.RESTAPIConstants;

public class GenericHTTPException extends Exception {

    private final RESTAPIConstants.StatusCode _status;
    private String _webStatusMessage;

    public GenericHTTPException(String message, String webStatusMessage, RESTAPIConstants.StatusCode statusCode) {
        super(message);
        this._webStatusMessage = webStatusMessage;
        this._status = statusCode;
    }

    public GenericHTTPException(String message, RESTAPIConstants.StatusCode statusCode) {
        super(message);
        this._status = statusCode;
    }

    public GenericHTTPException(String message, String webStatusMessage, RESTAPIConstants.StatusCode statusCode, Throwable cause) {
        super(message, cause);
        this._webStatusMessage = webStatusMessage;
        this._status = statusCode;
    }

    public GenericHTTPException(String message, RESTAPIConstants.StatusCode statusCode, Throwable cause) {
        super(message, cause);
        this._status = statusCode;
    }

    public RESTAPIConstants.StatusCode getStatusCode() {
        return this._status;
    }

    public String getWebStatusMessage() {
        if (this._webStatusMessage != null) {
            return this._webStatusMessage;
        }
        return this.getMessage();
    }
}

