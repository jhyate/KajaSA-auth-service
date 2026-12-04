
package com.kajasa.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * DTO que representa la solicitud para enviar un correo electrónico.
 *
 * <p>Contiene el destinatario, el asunto y el contenido del correo.
 * Todos los campos son obligatorios y están sujetos a validaciones.</p>
 */
@Getter
@NoArgsConstructor
public class EmailSendRequestDto {

    /**
     * Dirección de correo electrónico del destinatario.
     *
     * <p>Es obligatoria, debe tener un formato válido y no puede
     * superar los 254 caracteres.</p>
     */
    @NotBlank(message = "El correo electrónico es obligatorio")
    @Email(message = "El correo electrónico debe tener un formato válido")
    @Size(max = 254, message = "El correo electrónico no puede exceder los 254 caracteres")
    private String recipient;

    /**
     * Asunto del correo electrónico.
     *
     * <p>Es obligatorio y no puede superar los 255 caracteres.</p>
     */
    @NotBlank(message = "El asunto del correo electrónico es obligatorio")
    @Size(max = 255, message = "El asunto no puede exceder los 255 caracteres")
    private String subject;

    /**
     * Contenido del correo electrónico.
     *
     * <p>Es obligatorio y no puede superar los 20000 caracteres.</p>
     */
    @NotBlank(message = "El contenido del correo electrónico es obligatorio")
    @Size(max = 20000, message = "El contenido del correo electrónico no puede exceder los 20000 caracteres")
    private String body;
}
