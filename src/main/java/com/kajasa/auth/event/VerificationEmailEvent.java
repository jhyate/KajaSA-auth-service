package com.kajasa.auth.event;

/**
 * Evento publicado cuando se genera un código de verificación de correo.
 *
 * <p>Transporta temporalmente la información necesaria para enviar el
 * correo electrónico después de confirmar la transacción que almacena
 * el código de verificación.</p>
 *
 * @param recipient dirección de correo electrónico del destinatario.
 * @param userName nombre del usuario.
 * @param verificationCode código numérico de verificación.
 * @param expirationMinutes tiempo de vigencia del código en minutos.
 */
public record VerificationEmailEvent(
        String recipient,
        String userName,
        String verificationCode,
        int expirationMinutes
) {
}