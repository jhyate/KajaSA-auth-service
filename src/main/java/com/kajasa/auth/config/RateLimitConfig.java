package com.kajasa.auth.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de los límites de solicitudes de KajaSA Auth Service.
 * <p>
 * Registra las propiedades de configuración relacionadas con el control
 * de solicitudes, permitiendo que Spring Boot las vincule con los valores
 * definidos en los archivos de configuración de la aplicación.
 */
@Configuration
@EnableConfigurationProperties({
        RateLimitProperties.class,
        MailProperties.class,
        VerificationMailProperties.class
})
public class RateLimitConfig {
}
