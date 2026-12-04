package com.kajasa.auth.config;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Propiedades de configuración relacionadas con el envío de correos
 * electrónicos de KajaSA.
 *
 * <p>Permite centralizar la configuración de la dirección de correo
 * electrónico utilizada como remitente de los mensajes.</p>
 *
 * @param from dirección de correo electrónico del remitente.
 */
@Validated
@ConfigurationProperties(prefix = "kajasa.mail")
public record MailProperties(

        @NotBlank(message = "La dirección del remitente es obligatoria.")
        @Email(message = "La dirección del remitente debe ser válida.")
        String from

) {
}
