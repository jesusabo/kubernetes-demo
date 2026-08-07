package com.example.kubernetes.service.impl;

public class RemoteCallTimeoutException extends RuntimeException {

    public RemoteCallTimeoutException(String message, Throwable cause) {
        super(message, cause);
    }
}
