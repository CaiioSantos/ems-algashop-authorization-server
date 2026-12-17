package com.algaworks.algashop.authorizationserver.infrastructure.security.password;

import com.algaworks.algashop.authorizationserver.domain.model.user.AuthUserPasswordManager;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AuthUserPasswordManagerImpl implements AuthUserPasswordManager {


    private final PasswordEncoder passwordEncoder;

    public AuthUserPasswordManagerImpl(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public String generates() {
        return RandomStringUtils.secure().next(12);
    }

    @Override
    public String encrypt(String plainPassword) {
        return passwordEncoder.encode(plainPassword);
    }

    @Override
    public boolean matches(String encryptedPassword, String plainPassword) {
        return passwordEncoder.matches(plainPassword, encryptedPassword);
    }
}
