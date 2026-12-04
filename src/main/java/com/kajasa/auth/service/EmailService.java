package com.kajasa.auth.service;

public interface EmailService {

    void sendEmail(String recipient, String subject, String body);

}
