
package com.kajasa.auth.controller;

import com.kajasa.auth.dto.EmailSendRequestDto;
import com.kajasa.auth.service.EmailService;
import com.kajasa.auth.service.EmailTemplateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador REST encargado de gestionar las operaciones
 * relacionadas con el envío de correos electrónicos.
 *
 * <p>Expone endpoints HTTP para recibir solicitudes de envío
 * y delega el procesamiento al servicio correspondiente.</p>
 */
@RestController
@RequestMapping("${application.api.auth.main-url}/emails")
@Slf4j
@RequiredArgsConstructor
@Tag(
        name = "Email API",
        description = "API para la gestión de correos electrónicos."
)
public class EmailController {

    private final EmailService emailService;

    private final EmailTemplateService emailTemplateService;

    /**
     * Procesa una solicitud de envío de correo electrónico.
     *
     * <p>Valida los datos recibidos y delega el envío al servicio
     * {@link EmailService}. Si el envío se completa correctamente,
     * devuelve una respuesta HTTP 200.</p>
     *
     * @param emailSendRequestDto objeto que contiene el destinatario,
     *                            el asunto y el contenido del correo.
     * @return respuesta HTTP que indica que el correo fue enviado correctamente.
     */
    @PostMapping
    @Operation(
            summary = "Enviar correo electrónico",
            description = "Recibe una solicitud y procesa el envío de un correo electrónico."
    )
    public ResponseEntity<Void> sendEmail(
            @Valid @RequestBody EmailSendRequestDto emailSendRequestDto) {

        log.info("Processing email sending request.");

        emailService.sendEmail(
                emailSendRequestDto.getRecipient(),
                emailSendRequestDto.getSubject(),
                emailSendRequestDto.getBody()
        );

        log.info("Email sending request processed successfully.");

        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
