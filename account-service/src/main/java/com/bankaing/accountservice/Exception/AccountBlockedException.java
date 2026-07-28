package com.bankaing.accountservice.Exception;

public class AccountBlockedException extends RuntimeException {

    public AccountBlockedException(String accountNumber) {
        super("Account is blocked: " + accountNumber);
    }

}