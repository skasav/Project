package com.credit.bureau.commons.exception;

public class CreditScoreCalculationException extends RuntimeException {
    public CreditScoreCalculationException(String message) {
        super(message);
    }

    public CreditScoreCalculationException(String message, Throwable cause) {
        super(message, cause);
    }
}

