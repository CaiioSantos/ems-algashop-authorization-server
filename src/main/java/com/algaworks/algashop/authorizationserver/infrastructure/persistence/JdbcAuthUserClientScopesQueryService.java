package com.algaworks.algashop.authorizationserver.infrastructure.persistence;

import com.algaworks.algashop.authorizationserver.domain.model.user.AuthUserType;
import com.algaworks.algashop.authorizationserver.infrastructure.security.query.AuthUserClientScopesQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
public class JdbcAuthUserClientScopesQueryService implements AuthUserClientScopesQueryService {

    private final JdbcOperations jdbcOperations;

    private static final String QUERY = """
            SELECT scope
            FROM auth_user_type_client_scope
            WHERE auth_user_type = ? 
            AND client_id = ?
            """;

    @Override
    public Set<String> findAllowedScopesByRoles(AuthUserType authUserType, String clientId) {
        jdbcOperations.queryForList(QUERY, String.class, authUserType.name(), clientId);
        return Set.of();
    }
}
