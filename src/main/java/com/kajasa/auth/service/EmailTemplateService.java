package com.kajasa.auth.service;

public interface EmailTemplateService {

    String renderVerificationEmail(String userName, String verificationCode, int expirationMinutes);
}
