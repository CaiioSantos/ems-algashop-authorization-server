package com.algaworks.algashop.authorizationserver.infrastructure.persistence;

import com.algaworks.algashop.authorizationserver.domain.model.user.AuthUserType;
import com.algaworks.algashop.authorizationserver.infrastructure.security.query.ClientAllowedQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class JdbcClientAllowedQueryService implements ClientAllowedQueryService {

    private final JdbcOperations jdbcOperations;

    private static final String QUERY_FIND_BY_ROLE = """
           SELECT client_id 
           FROM auth_user_type_client_allowed 
           WHERE auth_user_type = ?
           """;

    @Override
    public Set<String> findByRole(AuthUserType role) {
        return new HashSet<>(jdbcOperations.queryForList(QUERY_FIND_BY_ROLE, String.class, role.name()));
    }

}
