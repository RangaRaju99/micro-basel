package com.baseltrack.service.impl;

import com.baseltrack.exception.EmailConfigurationException;
import com.baseltrack.exception.EmailDeliveryException;
import com.baseltrack.exception.EmailServiceDisabledException;
import com.baseltrack.exception.InvalidRequestException;
import com.baseltrack.service.EmailService;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailServiceImpl implements EmailService {
    private static final Logger log = LoggerFactory.getLogger(EmailServiceImpl.class);
    private static final int MAX_SUBJECT_LENGTH = 200;
    private static final int MAX_MESSAGE_LENGTH = 10_000;

    private final JavaMailSender mailSender;
    private final CircuitBreaker circuitBreaker;
    private final boolean enabled;
    private final String senderAddress;
    private final String mailPassword;

    public EmailServiceImpl(
            JavaMailSender mailSender,
            @org.springframework.beans.factory.annotation.Qualifier("gmailEmailCircuitBreaker")
            CircuitBreaker circuitBreaker,
            @Value("${app.mail.enabled:false}") boolean enabled,
            @Value("${spring.mail.username:}") String senderAddress,
            @Value("${spring.mail.password:}") String mailPassword) {
        this.mailSender = mailSender;
        this.circuitBreaker = circuitBreaker;
        this.enabled = enabled;
        this.senderAddress = senderAddress;
        this.mailPassword = mailPassword;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    @Override
    public void sendEmail(String recipient, String subject, String message) {
        if (!enabled) {
            throw new EmailServiceDisabledException("Email delivery is disabled");
        }
        validate(recipient, subject, message);
        if (senderAddress.isBlank() || mailPassword.isBlank()) {
            throw new EmailConfigurationException("Email provider credentials are not configured");
        }
        try {
            new InternetAddress(senderAddress).validate();
        } catch (AddressException failure) {
            throw new EmailConfigurationException("Configured email sender is invalid");
        }

        SimpleMailMessage email = new SimpleMailMessage();
        email.setFrom(senderAddress);
        email.setTo(recipient);
        email.setSubject(subject);
        email.setText(message);
        try {
            CircuitBreaker.decorateRunnable(circuitBreaker, () -> mailSender.send(email)).run();
            log.info("Email submitted to provider");
        } catch (MailException | CallNotPermittedException failure) {
            log.warn("Email submission failed ({})", failure.getClass().getSimpleName());
            throw new EmailDeliveryException("Email delivery is unavailable", failure);
        }
    }

    private static void validate(String recipient, String subject, String message) {
        if (recipient == null || recipient.isBlank()) {
            throw new InvalidRequestException("Email recipient is required");
        }
        try {
            InternetAddress address = new InternetAddress(recipient);
            address.validate();
        } catch (AddressException failure) {
            throw new InvalidRequestException("Email recipient is invalid");
        }
        if (subject == null || subject.isBlank() || subject.length() > MAX_SUBJECT_LENGTH
                || containsHeaderBreak(subject)) {
            throw new InvalidRequestException("Email subject is invalid");
        }
        if (message == null || message.isBlank() || message.length() > MAX_MESSAGE_LENGTH) {
            throw new InvalidRequestException("Email message is invalid");
        }
    }

    private static boolean containsHeaderBreak(String value) {
        return value.indexOf('\r') >= 0 || value.indexOf('\n') >= 0;
    }
}
