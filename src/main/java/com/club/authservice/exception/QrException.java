package com.club.authservice.exception;

import org.springframework.http.HttpStatus;

public class QrException extends RuntimeException {
    private final HttpStatus status;

    public QrException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}