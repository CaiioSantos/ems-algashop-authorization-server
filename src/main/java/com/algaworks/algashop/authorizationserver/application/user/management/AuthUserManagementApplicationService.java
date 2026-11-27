package com.algaworks.algashop.authorizationserver.application.user.management;

import com.algaworks.algashop.authorizationserver.application.security.SecurityCheckApplicationService;
import com.algaworks.algashop.authorizationserver.application.user.query.AuthUserNotFoundException;
import com.algaworks.algashop.authorizationserver.application.user.query.AuthUserOutput;
import com.algaworks.algashop.authorizationserver.application.user.query.AuthUserQueryService;
import com.algaworks.algashop.authorizationserver.domain.model.user.AuthUser;
import com.algaworks.algashop.authorizationserver.domain.model.user.AuthUserRepository;
import com.algaworks.algashop.authorizationserver.domain.model.user.AuthUserType;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.AccessDeniedException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthUserManagementApplicationService {

    private final AuthUserRepository authUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final SecurityCheckApplicationService securityCheckApplicationService;

    public AuthUserOutput createUser(AuthUserInput input) {
        if (!securityCheckApplicationService.canRegisterUserOfType(input.getType())) {
            throw new AuthUserTypeNotAllowedException("Cannot register user of type: " + input.getType());
        }

        if (authUserRepository.existsByEmail(input.getEmail())) {
            throw new AuthUserEmailAlreadyInUseException("User with email " + input.getEmail() + " already exists");
        }
        String tempPassword = RandomStringUtils.secure().nextAlphanumeric(12);
        System.out.println("Temporary password for user " + input.getEmail() + ": " + tempPassword);
        String passwordHash = passwordEncoder.encode(tempPassword);
        AuthUser user = AuthUser.brandNew(
                input.getName(), input.getEmail(), passwordHash, input.getType()
        );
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
}
