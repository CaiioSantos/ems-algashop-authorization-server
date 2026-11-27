package com.algaworks.algashop.authorizationserver.application.user.management;

public class AuthUserTypeNotAllowedException extends RuntimeException {

    public AuthUserTypeNotAllowedException(String message) {
        super(message);
    }
}
