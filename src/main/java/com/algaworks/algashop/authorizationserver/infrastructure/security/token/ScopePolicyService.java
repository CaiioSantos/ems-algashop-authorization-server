package com.algaworks.algashop.authorizationserver.infrastructure.security.token;

import com.algaworks.algashop.authorizationserver.domain.model.user.AuthUserType;
import com.algaworks.algashop.authorizationserver.infrastructure.security.query.AuthUserClientScopesQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ScopePolicyService {

    private final AuthUserClientScopesQueryService authUserClientScopesQueryService;

    public Set<String> resolveScopes(AuthUserType authUserType, String clientId, Set<String> requestedScopes) {
        Set<String> allowedScopesByRoles = authUserClientScopesQueryService.findAllowedScopesByRoles(authUserType, clientId);

        if (requestedScopes == null || requestedScopes.isEmpty()) {
            return allowedScopesByRoles;
        }

        return allowedScopesByRoles.stream()
                .filter(requestedScopes::contains)
                .collect(Collectors.toSet());
    }
}
