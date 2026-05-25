package com.example.maintenance.exception;

public class ValidationException extends RuntimeException {

    private final String messageKey;
    private final Object[] args;

    public ValidationException(String messageKey, Object... args) {
        super(messageKey);
        this.messageKey = messageKey;
        this.args = args;
    }

    public String getMessageKey() {
        return messageKey;
    }

    public Object[] getArgs() {
        return args;
    }
}
