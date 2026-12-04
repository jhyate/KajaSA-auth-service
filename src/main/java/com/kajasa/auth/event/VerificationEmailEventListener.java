package com.kajasa.auth.event;

import com.kajasa.auth.config.VerificationMailProperties;
import com.kajasa.auth.exception.EmailSendingException;
import com.kajasa.auth.service.EmailService;
import com.kajasa.auth.service.EmailTemplateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Listener encargado de gestionar el envío de correos electrónicos
 * para la verificación de cuentas de usuario.
 *
 * <p>Recibe los eventos de generación de códigos de verificación y
 * procesa la plantilla HTML correspondiente para enviar el correo
 * electrónico al destinatario.</p>
 *
 * <p>El procesamiento se ejecuta después de confirmar la transacción
 * mediante {@link TransactionPhase#AFTER_COMMIT}, evitando que los
 * errores relacionados con el envío del correo afecten la operación
 * que generó y almacenó el código de verificación.</p>
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class VerificationEmailEventListener {

    private final EmailTemplateService emailTemplateService;

    private final EmailService emailService;

    private final VerificationMailProperties mailProperties;

    /**
     * Procesa el evento de verificación y gestiona el envío del correo
     * electrónico correspondiente.
     *
     * <p>Genera el contenido HTML mediante {@link EmailTemplateService}
     * y posteriormente utiliza {@link EmailService} para enviar el mensaje.</p>
     *
     * @param event evento que contiene los datos necesarios para generar
     *              y enviar el correo de verificación.
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    void handleVerificationEmail(VerificationEmailEvent event) {

        try {
            String templateContent = emailTemplateService
                    .renderVerificationEmail(
                            event.userName(),
                            event.verificationCode(),
                            event.expirationMinutes());

            emailService.sendEmail(
                    event.recipient(),
                    mailProperties.subject(),
                    templateContent);

            log.info("Correo de verificación enviado correctamente.");

        } catch (EmailSendingException emailSendingException) {
            log.error("No fue posible enviar el correo de verificación.");
        }
    }
}
