package com.walletapi.exception;

public class DuplicateAccountException extends IllegalArgumentException {
    public DuplicateAccountException(String currency) {
        super("User already has an account in " + currency);
    }
}
