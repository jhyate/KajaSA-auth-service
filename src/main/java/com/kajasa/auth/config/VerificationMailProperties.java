package com.kajasa.auth.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Propiedades de configuración relacionadas con los correos
 * electrónicos de verificación de KajaSA.
 *
 * @param subject asunto utilizado en los correos de verificación.
 */
@Validated
@ConfigurationProperties(prefix = "kajasa.mail.verification")
public record VerificationMailProperties(@NotBlank(message = "El asunto del correo de verificación es obligatorio.")
                                         String subject) {
}
