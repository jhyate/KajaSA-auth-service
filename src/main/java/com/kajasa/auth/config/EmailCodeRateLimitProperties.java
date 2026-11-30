package com.kajasa.auth.config;

import jakarta.validation.constraints.Positive;

/**
 * Propiedades de configuración para controlar los límites de solicitudes
 * de códigos de verificación de correo electrónico.
 * <p>
 * Define el intervalo mínimo entre solicitudes, la cantidad máxima
 * permitida y la ventana de tiempo utilizada para contabilizarlas.
 */
public record EmailCodeRateLimitProperties(
        @Positive
        int cooldownSeconds,
        @Positive
        int maxRequests,
        @Positive
        int windowMinutes) implements RateLimitConfigProperties {
}
