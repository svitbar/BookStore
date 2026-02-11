package com.epam.rd.autocode.spring.project.exception;

import org.springframework.security.authentication.AccountStatusException;

public class AccountBlockedException extends AccountStatusException {
    public AccountBlockedException(String message) {
        super(message);
    }
}
