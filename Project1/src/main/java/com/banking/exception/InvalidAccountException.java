package com.banking.exception;

public final class InvalidAccountException extends BankingException {
    public InvalidAccountException(String message) {
        super(message);
    }
}
