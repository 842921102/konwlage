package com.ruoyi.kb.dify.exception;

public class DifyException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public DifyException(String message) {
        super(message);
    }

    public DifyException(String message, Throwable cause) {
        super(message, cause);
    }
}
