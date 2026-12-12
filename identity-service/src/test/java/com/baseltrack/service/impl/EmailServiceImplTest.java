package com.baseltrack.service.impl;

import com.baseltrack.exception.EmailDeliveryException;
import com.baseltrack.exception.EmailConfigurationException;
import com.baseltrack.exception.EmailServiceDisabledException;
import com.baseltrack.exception.InvalidRequestException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import org.junit.jupiter.api.Test;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.doThrow;
import org.mockito.ArgumentCaptor;

class EmailServiceImplTest {
    private final JavaMailSender mailSender = mock(JavaMailSender.class);

    @Test
    void submitsPlainTextMailWithConfiguredSender() {
        EmailServiceImpl service = service(true, "no-reply@example.test");

        service.sendEmail("user@example.test", "Reset password", "Use the reset link.");

        ArgumentCaptor<SimpleMailMessage> message = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(message.capture());
        assertEquals("no-reply@example.test", message.getValue().getFrom());
        assertEquals("user@example.test", message.getValue().getTo()[0]);
        assertEquals("Reset password", message.getValue().getSubject());
        assertEquals("Use the reset link.", message.getValue().getText());
    }

    @Test
    void rejectsUnsafeEmailHeadersAndInvalidRecipients() {
        EmailServiceImpl service = service(true, "no-reply@example.test");

        assertThrows(InvalidRequestException.class,
                () -> service.sendEmail("user@example.test", "Reset\r\nBcc: other@example.test", "Body"));
        assertThrows(InvalidRequestException.class,
                () -> service.sendEmail("not-an-address", "Reset", "Body"));
    }

    @Test
    void disabledEmailDoesNotContactProvider() {
        EmailServiceImpl service = service(false, "");

        assertThrows(EmailServiceDisabledException.class,
                () -> service.sendEmail("user@example.test", "Reset", "Body"));
    }

    @Test
    void enabledEmailRequiresProviderCredentials() {
        EmailServiceImpl service = new EmailServiceImpl(
                mailSender, CircuitBreaker.ofDefaults("test-email-config"), true, "", "");

        assertThrows(EmailConfigurationException.class,
                () -> service.sendEmail("user@example.test", "Reset", "Body"));
    }

    @Test
    void rejectsInvalidConfiguredSender() {
        EmailServiceImpl service = new EmailServiceImpl(
                mailSender, CircuitBreaker.ofDefaults("test-email-sender"), true,
                "invalid-sender", "test-app-password");

        assertThrows(EmailConfigurationException.class,
                () -> service.sendEmail("user@example.test", "Reset", "Body"));
    }

    @Test
    void translatesProviderFailuresWithoutExposingProviderDetails() {
        doThrow(new MailSendException("provider details")).when(mailSender).send(any(SimpleMailMessage.class));
        EmailServiceImpl service = service(true, "no-reply@example.test");

        EmailDeliveryException failure = assertThrows(EmailDeliveryException.class,
                () -> service.sendEmail("user@example.test", "Reset", "Body"));

        assertEquals("Email delivery is unavailable", failure.getMessage());
    }

    private EmailServiceImpl service(boolean enabled, String sender) {
        return new EmailServiceImpl(mailSender, CircuitBreaker.ofDefaults("test-email"), enabled, sender,
                enabled ? "test-app-password" : "");
    }
}
