package com.algaworks.algashop.authorizationserver.application.user.management;

import com.algaworks.algashop.authorizationserver.application.user.UserAccountProperties;
import com.algaworks.algashop.authorizationserver.application.user.query.AuthUserNotFoundException;
import com.algaworks.algashop.authorizationserver.domain.model.user.AuthUser;
import com.algaworks.algashop.authorizationserver.domain.model.user.AuthUserPasswordManager;
import com.algaworks.algashop.authorizationserver.domain.model.user.AuthUserRepository;
import com.algaworks.algashop.authorizationserver.domain.model.user.VerificationTokenHasher;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class PasswordManagementApplicationService {

    private final AuthUserRepository authUserRepository;
    private final UserAccountProperties userAccountProperties;
    private final AuthUserPasswordManager authUserPasswordManager;
    private final VerificationTokenHasher tokenHasher;


    public void changePasswordWithToken(String plainToken, String newPlainPassword) {
        String hashedToken = tokenHasher.hash(plainToken);
        AuthUser authUser = authUserRepository.findByVerificationToken(hashedToken)
                .orElseThrow(() -> new IllegalArgumentException("Invalid verification token")
                );
        try {
            authUser.changePasswordWithToken(plainToken, newPlainPassword, authUserPasswordManager, tokenHasher);

        } catch (IllegalArgumentException | IllegalStateException e) {
            throw new AccessDeniedException("Failed to change password: " + e.getMessage(), e);
        }

        authUserRepository.save(authUser);
    }

    public void requestPasswordChange(UUID userId) {
        AuthUser authUser = authUserRepository.findById(userId)
                .orElseThrow(() -> new AuthUserNotFoundException("User not found with ID: " + userId));

        String plainToken = authUser.generateVerificationToken(userAccountProperties.getToken().getPasswordResetTtl(), tokenHasher);
        System.out.println("Password reset token for user " + authUser.getEmail() + ": " + plainToken);
        authUserRepository.save(authUser);
    }
}
