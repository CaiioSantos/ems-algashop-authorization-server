package com.algaworks.algashop.authorizationserver.application.user.management;

import com.algaworks.algashop.authorizationserver.application.security.SecurityCheckApplicationService;
import com.algaworks.algashop.authorizationserver.application.user.UserAccountProperties;
import com.algaworks.algashop.authorizationserver.application.user.mail.AuthUserMailSender;
import com.algaworks.algashop.authorizationserver.application.user.query.AuthUserNotFoundException;
import com.algaworks.algashop.authorizationserver.application.user.query.AuthUserOutput;
import com.algaworks.algashop.authorizationserver.domain.model.user.*;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthUserManagementApplicationService {

    private final AuthUserRepository authUserRepository;
    private final SecurityCheckApplicationService securityCheckApplicationService;
    private final UserAccountProperties userAccountProperties;
    private final AuthUserPasswordManager passwordManager ;
    private final VerificationTokenHasher tokenHasher;

    private final AuthUserMailSender authUserMailSender;

    public AuthUserOutput createUser(AuthUserInput input) {
        if (!securityCheckApplicationService.canRegisterUserOfType(input.getType())) {
            throw new AuthUserTypeNotAllowedException("Cannot register user of type: " + input.getType());
        }

        if (authUserRepository.existsByEmail(input.getEmail())) {
            throw new AuthUserEmailAlreadyInUseException("User with email " + input.getEmail() + " already exists");
        }
        AuthUser user = AuthUser.brandNew(
                input.getName(),
                input.getEmail(),
                passwordManager,
                input.getType()
        );

        String plainToken = user.generateVerificationToken(userAccountProperties.getToken().getActivationTtl(), tokenHasher);
        authUserMailSender.sendActivationMail(user, plainToken);
        return AuthUserOutput.from(authUserRepository.save(user));
    }

    public void deleteUser(UUID userId) {
        AuthUser user = authUserRepository.findById(userId)
                .orElseThrow(() -> new AuthUserNotFoundException("User not found with id: " + userId));
        user.anonymize();
        authUserRepository.save(user);
    }

    public AuthUserOutput updateUser(UUID userId, AuthUserUpdateInput input) throws AccessDeniedException {
        AuthUser user = authUserRepository.findById(userId)
                .orElseThrow(() -> new AuthUserNotFoundException("User not found with id: " + userId));

        this.verifyCanEditUser(user, input);

        user.setName(input.getName());
        user.setType(input.getType());
        user.setEnabled(input.isEnabled());
        return AuthUserOutput.from(authUserRepository.save(user));
    }

    private void verifyCanEditUser(AuthUser user, @NotNull AuthUserUpdateInput input) throws AccessDeniedException {
        if (!securityCheckApplicationService.canEditUser(user.getType(), user.getId())) {
            throw new AccessDeniedException("Cannot edit user of type: " + user.getType());
        }

        if (!securityCheckApplicationService.canChangeUserType(user.getType(), input.getType())) {
            throw new AccessDeniedException("Cannot change user type from " + user.getType() + " to " + input.getType());
        }
    }

    public AuthUserOutput updateProfile(UUID id, MyUserUpdateInput updatedProfile) throws AccessDeniedException {
        AuthUser user = authUserRepository.findById(id)
                .orElseThrow(() -> new AuthUserNotFoundException("User not found with id: " + id));

        if (!securityCheckApplicationService.canEditUser(user.getType(), user.getId())) {
            throw new AccessDeniedException("Cannot update profile of user with id: " + id);
        }
        user.setName(updatedProfile.getName());
        return AuthUserOutput.from(authUserRepository.save(user));
    }

    public void deleteProfile(UUID authenticatedUserId) {
        AuthUser user = authUserRepository.findById(authenticatedUserId)
                .orElseThrow(() -> new AuthUserNotFoundException("User not found with id: " + authenticatedUserId));

        this.verifyCanArchiveOwnUser(user);
        user.anonymize();
        authUserRepository.save(user);
    }

    private void verifyCanArchiveOwnUser(AuthUser user){
        if (securityCheckApplicationService.getAuthenticatedUserId().equals(user.getId()) &&
                user.getType() != AuthUserType.CUSTOMER) {
            throw new AccessDeniedException("Only CUSTOMER users can delete their own profile");
        }
    }
}
