package com.example.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class BaseException extends RuntimeException {
    private final String errorCode;
    private final HttpStatus status;
    private final Object[] args;

    public BaseException(String errorCode, String message, HttpStatus status) {
        this(errorCode, message, status, (Throwable) null);
    }

    public BaseException(String errorCode, String message, HttpStatus status, Throwable cause) {
        this(errorCode, message, status, cause, (Object[]) null);
    }

    public BaseException(String errorCode, String message, HttpStatus status, Object... args) {
        this(errorCode, message, status, null, args);
    }

    public BaseException(String errorCode, String message, HttpStatus status, Throwable cause, Object... args) {
        super(message, cause);
        this.errorCode = errorCode;
        this.status = status;
        this.args = args;
    }
}
