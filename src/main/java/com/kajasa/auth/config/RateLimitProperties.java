package com.kajasa.auth.config;

import jakarta.validation.Valid;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Propiedades de configuración para el control de límites de solicitudes
 * de las operaciones sensibles de autenticación.
 * <p>
 * Agrupa las configuraciones específicas de cada operación, como los
 * códigos de verificación de correo y la recuperación de contraseñas.
 */
@ConfigurationProperties(prefix = "kajasa.security.rate-limit")
@Validated
public record RateLimitProperties(@Valid EmailCodeRateLimitProperties emailCode,
                                  @Valid PasswordResetRateLimitProperties passwordReset) {
}
