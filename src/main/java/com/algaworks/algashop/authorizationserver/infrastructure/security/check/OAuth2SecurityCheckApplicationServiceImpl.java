package com.algaworks.algashop.authorizationserver.infrastructure.security.check;

import com.algaworks.algashop.authorizationserver.application.security.SecurityCheckApplicationService;
import com.algaworks.algashop.authorizationserver.domain.model.user.AuthUserType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;


import java.util.UUID;

@Slf4j
@Service(value = "securityCheck")
public class OAuth2SecurityCheckApplicationServiceImpl implements SecurityCheckApplicationService {

    private static final String SCOPE_USER_WRITE = "SCOPE_users:write";
    private static final String ROLE_MANAGER = "ROLE_" + AuthUserType.MANAGER.name();
    @Override
    public UUID getAuthenticatedUserId() {
        if (isMachineAuthenticated()) {
            throw new AccessDeniedException("Machine-to-machine authentication does not have a user ID");
        }
        Jwt jwt = this.getJwt();
        try {
            return UUID.fromString(jwt.getSubject());
        } catch (IllegalAccessError e) {
            log.error("Invalid user ID format: {}", jwt.getSubject(), e);
            throw new AccessDeniedException("Invalid user ID format");
        }
    }

    @Override
    public boolean isAuthenticated() {
        try {
            return this.getAuthentication().isAuthenticated();
        } catch (IllegalStateException e) {
            log.debug("No authentication found in the security context", e);
            return false;
        }
    }

    private Authentication getAuthentication() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new IllegalStateException("No authentication found in the security context");
        }
        return authentication;
    }

    @Override
    public boolean isMachineAuthenticated() {
        Jwt jwt;
        try {
            jwt = this.getJwt();
        } catch (IllegalStateException e) {
            log.debug("No JWT found in the authentication principal", e);
            return false;
        }
        return jwt.getAudience().contains(jwt.getSubject());
    }

    private Jwt getJwt() {
        Authentication authentication = this.getAuthentication();
        if (authentication.getPrincipal() instanceof Jwt jwt) {
            jwt.getAudience().contains(jwt.getSubject());
            return jwt;
        }
        throw new IllegalStateException("Authentication principal is not a Jwt");
    }

    @Override
    public boolean canAccessOwnProfile() {
        return this.isAuthenticated() && !this.isMachineAuthenticated();
    }

    @Override
    public boolean canRegisterUserOfType(AuthUserType registrationUserType) {
        if (!isAuthenticated()) {
            return false;
        }
        if (!hasAuthority(SCOPE_USER_WRITE)) {
            return false;
        }
        if (registrationUserType == AuthUserType.CUSTOMER) {
            return isMachineAuthenticated();
        }
        if (hasAuthority(ROLE_MANAGER)) {
            return registrationUserType == AuthUserType.MANAGER || registrationUserType == AuthUserType.OPERATOR;
        }
        return true;
    }

    @Override
    public boolean canEditUser(AuthUserType editType, UUID editUserId) {
        if (isMachineAuthenticated()) {
            return false;
        }

        try {
            if (getAuthenticatedUserId().equals(editUserId)) {
                return true;
            }
        } catch (AccessDeniedException e) {
            return false;
        }

        if (hasAuthority(ROLE_MANAGER)) {
            return editType == AuthUserType.MANAGER || editType == AuthUserType.OPERATOR;
        }

        return false;
    }

    @Override
    public boolean canChangeUserType(AuthUserType currentType, AuthUserType newType) {
        if (currentType == newType) {
            return true;
        }

        if (hasAuthority(ROLE_MANAGER)) {
            if (currentType == AuthUserType.MANAGER && newType == AuthUserType.OPERATOR){
             return true;
            }
            if (currentType == AuthUserType.OPERATOR && newType == AuthUserType.MANAGER) {
                return true;
            }
        }

        return false;
    }

    private boolean hasAuthority(String scopeUserWrite) {
    Authentication authentication;
        try {
            authentication = this.getAuthentication();
        } catch (IllegalStateException e) {
            log.debug("No authentication found in the security context", e);
            return false;
        }
        return authentication.getAuthorities().stream()
                .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals(scopeUserWrite));
    }
}
