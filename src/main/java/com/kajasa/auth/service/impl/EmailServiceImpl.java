package com.kajasa.auth.service.impl;

import com.kajasa.auth.config.MailProperties;
import com.kajasa.auth.exception.EmailSendingException;
import com.kajasa.auth.service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

/**
 * Implementación del servicio encargado del envío de correos electrónicos.
 *
 * <p>Utiliza JavaMailSender de Spring para enviar mensajes mediante
 * un servidor SMTP configurado en la aplicación.</p>
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender javaMailSender;

    private final MailProperties mailProperties;

    /**
     * Envía un correo electrónico al destinatario especificado.
     *
     * <p>Construye y envía un mensaje de correo utilizando el servidor SMTP
     * configurado en la aplicación.</p>
     *
     * @param recipient dirección de correo electrónico del destinatario.
     * @param subject   asunto del correo electrónico.
     * @param body      contenido del correo electrónico.
     * @throws EmailSendingException si ocurre un error durante la construcción
     *                               o el envío del correo electrónico.
     */
    @Override
    public void sendEmail(String recipient, String subject, String body) {

        try {

            MimeMessage mimeMessage = javaMailSender.createMimeMessage();

            MimeMessageHelper message = new MimeMessageHelper(
                    mimeMessage, true, "UTF-8"
            );

            message.setFrom(mailProperties.from());
            message.setTo(recipient);
            message.setSubject(subject);
            message.setText(body, true);

            javaMailSender.send(mimeMessage);

            log.info("Correo electrónico enviado correctamente.");

        } catch (MessagingException | MailException e) {
            log.error("Error al enviar el correo electrónico.");
            throw new EmailSendingException(
                    "No fue posible enviar el correo electrónico.", e
            );
        }
    }
}
