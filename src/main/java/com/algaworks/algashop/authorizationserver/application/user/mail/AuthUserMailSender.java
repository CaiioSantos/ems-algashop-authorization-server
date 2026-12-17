package com.algaworks.algashop.authorizationserver.application.user.mail;

import com.algaworks.algashop.authorizationserver.domain.model.user.AuthUser;

public interface AuthUserMailSender {
    void sendActivationMail(AuthUser user, String activationToken);
    void sendPasswordChangeEmail(AuthUser user, String passwordChangeToken);
}
