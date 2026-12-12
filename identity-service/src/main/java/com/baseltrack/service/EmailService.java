package com.baseltrack.service;

public interface EmailService {
    boolean isEnabled();

    void sendEmail(String recipient, String subject, String message);
}
