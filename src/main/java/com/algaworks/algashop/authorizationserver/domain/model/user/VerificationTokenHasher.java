package com.algaworks.algashop.authorizationserver.domain.model.user;

public interface VerificationTokenHasher {
    String generate();
    String hash(String token);
    boolean isEqual(String hashedToken, String token);
}
