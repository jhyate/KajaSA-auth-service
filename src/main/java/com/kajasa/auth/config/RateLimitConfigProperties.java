package com.kajasa.auth.config;

/**
 * Define las propiedades comunes para la configuración
 * de límites de solicitudes.
 */
public interface RateLimitConfigProperties {

    int cooldownSeconds();

    int maxRequests();

    int windowMinutes();
}
