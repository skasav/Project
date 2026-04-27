package com.credit.bureau.commons.exception;

public class EligibilityCheckException extends RuntimeException {
    public EligibilityCheckException(String message) {
        super(message);
    }

    public EligibilityCheckException(String message, Throwable cause) {
        super(message, cause);
    }
}

