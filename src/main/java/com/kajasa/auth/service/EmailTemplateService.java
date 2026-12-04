package com.kajasa.auth.service;

public interface EmailTemplateService {

    String renderVerificationEmail(String verificationCode, int expirationMinutes);
}
