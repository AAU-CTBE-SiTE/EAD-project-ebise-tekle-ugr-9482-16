package com.slotwise.auth_user_service.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;

@Service
public class InvitationEmailService {

    private final JavaMailSender mailSender;

    @Value("${app.mail.from}")
    private String from;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    public InvitationEmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendInvitation(
            String recipientEmail,
            String businessName,
            String role,
            java.time.LocalDateTime expiresAt) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(from);
        message.setTo(recipientEmail);
        message.setSubject("You're invited to join " + businessName);

        String formattedExpiry = expiresAt.format(
                DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")
        );

        String body = """
                Hello,

                You have been invited to join %s on SLOTWISE.

                Your assigned role: %s

                Invitation expires: %s

                To accept your invitation:

                1. Visit SLOTWISE: %s
                2. Log in using this email address.
                3. Open your invitations.
                4. Accept the pending invitation.

                If you did not expect this invitation, you can ignore this email.

                Thank you,
                SLOTWISE Team
                """.formatted(
                businessName,
                role,
                formattedExpiry,
                frontendUrl
        );

        message.setText(body);

        mailSender.send(message);
    }
}
