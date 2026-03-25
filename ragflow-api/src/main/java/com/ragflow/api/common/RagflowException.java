package com.ragflow.api.common;

public class RagflowException extends RuntimeException {
    private final int code;

    public RagflowException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}

