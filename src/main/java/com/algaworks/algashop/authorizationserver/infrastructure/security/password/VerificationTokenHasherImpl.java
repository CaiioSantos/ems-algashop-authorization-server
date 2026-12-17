package com.algaworks.algashop.authorizationserver.infrastructure.security.password;

import com.algaworks.algashop.authorizationserver.domain.model.user.VerificationTokenHasher;
import lombok.SneakyThrows;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

@Component
public class VerificationTokenHasherImpl implements VerificationTokenHasher {

    @Override
    public String generate() {
        return RandomStringUtils.secure().nextAlphabetic(12);
    }

    @Override
    @SneakyThrows
    public String hash(String token) {
        MessageDigest instance = MessageDigest.getInstance("SHA-256");
        byte[] hash = instance.digest(token.getBytes(StandardCharsets.UTF_8));

        return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);

    }

    @Override
    public boolean isEqual(String hashedToken, String token) {
        return MessageDigest.isEqual(hashedToken.getBytes(StandardCharsets.UTF_8), hash(token).getBytes(StandardCharsets.UTF_8));
    }
}
