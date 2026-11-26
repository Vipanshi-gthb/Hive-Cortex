package com.hivecortex.ai.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
public class AiResponseException extends RuntimeException {

    private final String errorCode;

    public AiResponseException(String message) {
        super(message);
        this.errorCode = "AI_SERVICE_ERROR";
    }

    public AiResponseException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public AiResponseException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
