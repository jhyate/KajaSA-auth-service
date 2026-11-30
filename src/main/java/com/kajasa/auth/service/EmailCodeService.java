package com.kajasa.auth.service;

import java.util.UUID;

/**
 * Servicio encargado de gestionar los códigos de verificación
 * de correo electrónico.
 * Administra su generación, protección mediante HMAC-SHA-256,
 * almacenamiento, validación, expiración y control de intentos.
 */
public interface EmailCodeService {

    void sendVerificationCode(UUID userId);

    void verifyEmailCode(UUID userId, String code);
}
