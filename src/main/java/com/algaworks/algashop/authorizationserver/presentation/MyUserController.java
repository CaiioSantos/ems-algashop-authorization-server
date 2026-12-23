package com.algaworks.algashop.authorizationserver.presentation;

import com.algaworks.algashop.authorizationserver.application.security.SecurityCheckApplicationService;
import com.algaworks.algashop.authorizationserver.application.user.management.AuthUserManagementApplicationService;
import com.algaworks.algashop.authorizationserver.application.user.management.MyUserUpdateInput;
import com.algaworks.algashop.authorizationserver.application.user.management.PasswordManagementApplicationService;
import com.algaworks.algashop.authorizationserver.application.user.query.AuthUserOutput;
import com.algaworks.algashop.authorizationserver.application.user.query.AuthUserQueryService;
import com.algaworks.algashop.authorizationserver.infrastructure.security.check.SecurityAnnotations;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.nio.file.AccessDeniedException;

@RestController
@RequestMapping("/api/v1/users/me")
@RequiredArgsConstructor
public class MyUserController {

    private final SecurityCheckApplicationService securityCheck;
    private final AuthUserQueryService authUserQueryService;
    private final PasswordManagementApplicationService passwordManagementApplicationService;
    private final AuthUserManagementApplicationService managementService;

    @GetMapping
    @SecurityAnnotations.CanAccessOwnProfile
    public AuthUserOutput getMe() {
        return authUserQueryService.findById(securityCheck.getAuthenticatedUserId());
    }

    @PostMapping("/password-change")
    @SecurityAnnotations.CanAccessOwnProfile
    public void requestPasswordChange() {
        passwordManagementApplicationService.requestPasswordChange(securityCheck.getAuthenticatedUserId());
    }

    @PutMapping
    @SecurityAnnotations.CanAccessOwnProfile
    public void updateProfile(@Valid @RequestBody MyUserUpdateInput updatedProfile) throws AccessDeniedException {
        managementService.updateProfile(securityCheck.getAuthenticatedUserId(), updatedProfile);
    }

    @DeleteMapping
    @SecurityAnnotations.CanDeleteOwnProfile
    public void deleteProfile() throws AccessDeniedException {
        managementService.deleteProfile(securityCheck.getAuthenticatedUserId());
    }

}
