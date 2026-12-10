package com.addon.eventplatform.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class MailService {
    private final ObjectProvider<JavaMailSender> senderProvider;

    @Value("${app.mail.enabled}") private boolean enabled;
    @Value("${app.mail.from}") private String from;

    public MailService(ObjectProvider<JavaMailSender> senderProvider) {
        this.senderProvider = senderProvider;
    }

    /** Runs in a background thread; failures are logged and never break the registration. */
    @Async
    public void sendRegistrationConfirmation(String to, String name, String eventName, String when,
                                             String where, String code, String ticketUrl) {
        if (!enabled) {
            log.info("Mail disabled - confirmation for {} (reg {}) not sent", to, code);
            return;
        }
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(from);
            msg.setTo(to);
            msg.setSubject("Registration confirmed: " + eventName);
            msg.setText("Hi " + name + ",\n\nYou are registered for " + eventName + ".\n\n"
                    + "Registration ID: " + code + "\nWhen: " + when + "\nWhere: " + where + "\n\n"
                    + "Your ticket: " + ticketUrl + "\n\nSee you there!");
            JavaMailSender sender = senderProvider.getIfAvailable();
            if (sender == null) { log.warn("No JavaMailSender configured"); return; }
            sender.send(msg);
            log.info("Confirmation email sent to {} for {}", to, code);
        } catch (Exception e) {
            log.error("Failed to send confirmation email to {}", to, e);
        }
    }
}
