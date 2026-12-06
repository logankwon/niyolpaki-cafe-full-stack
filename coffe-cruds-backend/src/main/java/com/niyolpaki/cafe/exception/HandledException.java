package com.niyolpaki.cafe.exception;

public class HandledException extends RuntimeException {

    private final String code;

    public HandledException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
