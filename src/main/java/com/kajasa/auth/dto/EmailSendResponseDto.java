
package com.kajasa.auth.dto;

import java.time.Instant;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * DTO que representa la respuesta de una operación de envío
 * de correo electrónico.
 *
 * <p>Contiene el resultado de la operación, un mensaje descriptivo
 * y la fecha y hora en que se generó la respuesta.</p>
 *
 * <p>Se utiliza para comunicar al cliente el resultado del
 * procesamiento de una solicitud de envío de correo.</p>
 */
@Data
@ToString
@NoArgsConstructor
public class EmailSendResponseDto {

    /**
     * Indica si la operación de envío de correo electrónico
     * se completó correctamente.
     */
    private Boolean success;

    /**
     * Mensaje descriptivo sobre el resultado de la operación.
     */
    private String message;

    /**
     * Fecha y hora en que se generó la respuesta.
     *
     * <p>Se representa mediante un instante UTC.</p>
     */
    private Instant timestamp;
}
