package com.banking.exception;

/** Checked base exception for expected banking rule failures. */
public class BankingException extends Exception {
    public BankingException(String message) {
        super(message);
    }
}
