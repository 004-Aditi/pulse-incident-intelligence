
package com.pulse.notification;

import com.pulse.entity.Incident;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class GmailNotificationService implements NotificationService {

    private final JavaMailSender mailSender;
    private final String senderEmail;

    public GmailNotificationService(
            JavaMailSender mailSender,
            @Value("${spring.mail.username}") String senderEmail) {

        this.mailSender = mailSender;
        this.senderEmail = senderEmail;
    }

    @Override
    public void notifyOnCallEngineer(
            Incident incident,
            OnCallEngineer engineer) {

        if (engineer.email() == null || engineer.email().isBlank()) {
            throw new IllegalArgumentException(
                    "On-call engineer email is missing");
        }

        if (senderEmail == null || senderEmail.isBlank()) {
            throw new IllegalStateException(
                    "Gmail sender address is missing");
        }

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(senderEmail);
        message.setTo(engineer.email());

        message.setSubject(
                "[PULSE CRITICAL ALERT] Incident #" + incident.getId());

        message.setText("""
                A critical incident has been detected by Pulse.

                Incident ID: %s
                Title: %s
                Severity: %s
                Status: %s
                Event Count: %d

                Please investigate this incident.

                - Pulse Incident Intelligence
                """.formatted(
                incident.getId(),
                incident.getTitle(),
                incident.getSeverity(),
                incident.getStatus(),
                incident.getEventCount()));

        mailSender.send(message);
    }
}