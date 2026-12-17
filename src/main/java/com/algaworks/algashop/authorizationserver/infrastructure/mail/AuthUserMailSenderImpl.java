package com.algaworks.algashop.authorizationserver.infrastructure.mail;

import com.algaworks.algashop.authorizationserver.application.user.UserAccountProperties;
import com.algaworks.algashop.authorizationserver.application.user.mail.AuthUserMailSender;
import com.algaworks.algashop.authorizationserver.domain.model.user.AuthUser;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMailMessage;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.time.Duration;

@Component
@Slf4j
@RequiredArgsConstructor
public class AuthUserMailSenderImpl implements AuthUserMailSender {

    private final JavaMailSender mailSender;
    private final UserAccountProperties properties;

    @Override
    @Async
    public void sendActivationMail(AuthUser user, String activationToken) {
        log.info("Sending activation mail to {} with token {}", user.getEmail(), activationToken);
        String subject = "AlgaShop - Activate your account";
        String formatedDuration = formatDuration(properties.getToken().getActivationTtl());
        URI link = buildLink(activationToken);
        String body = """
                Hello %s,
                Use the link below to set your password and activate your account:
                %s
                This link will expire in %s.
                """.formatted(user.getName(), link, formatedDuration);
        sendEmail(user.getEmail(), subject, body);

    }

    private URI buildLink(String activationToken) {
        return UriComponentsBuilder.fromUriString(properties.getMail().getPasswordChangeUrl())
                .queryParam("token", activationToken)
                .build()
                .toUri();
    }

    private String formatDuration(@NotNull Duration activationTtl) {
        long hours = activationTtl.toHours();
        if (hours > 0) {
            return hours + " hour(s)";
        }
        long minutes = activationTtl.toMinutes();
        return minutes + " minute(s)";
    }

    @Override
    @Async
    public void sendPasswordChangeEmail(AuthUser user, String passwordChangeToken) {
        log.info("Sending password change mail to {} with token {}", user.getEmail(), passwordChangeToken);
        String subject = "AlgaShop - Change your password";
        String formatedDuration = formatDuration(properties.getToken().getPasswordResetTtl());
        URI link = buildLink(passwordChangeToken);
        String body = """
                Hello %s,
                Use the link below to set your password and activate your account:
                %s
                This link will expire in %s.
                """.formatted(user.getName(), link, formatedDuration);
        sendEmail(user.getEmail(), subject, body);
    }

    private void sendEmail(String to, String subject, String body) {
        try {
            log.info("Sending email to {} with subject {} and body {}", to, subject, body);
            var message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, false, "UTF-8");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(body, true);
            mailSender.send(message);
        } catch (Exception e) {
            log.error("Failed to send email to {} with subject {} and body {}", to, subject, body, e);
        }
    }
}
