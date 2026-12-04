package com.kajasa.auth.service.impl;

import com.kajasa.auth.service.EmailService;
import com.kajasa.auth.service.EmailTemplateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

/**
 * Implementación del servicio encargado de procesar las plantillas HTML
 * utilizadas para el envío de correos electrónicos.
 *
 * <p>Utiliza Thymeleaf para incorporar información dinámica en las plantillas,
 * generando el contenido HTML que posteriormente será utilizado por
 * {@link EmailService} para el envío de los correos electrónicos.</p>
 *
 * <p>No es responsable del envío de correos ni de la gestión de conexiones
 * SMTP; su responsabilidad se limita al procesamiento de plantillas.</p>
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class EmailTemplateServiceImpl implements EmailTemplateService {

    private final SpringTemplateEngine springTemplateEngine;

    /**
     * Procesa la plantilla HTML del correo de verificación de cuenta.
     *
     * <p>Incorpora los datos dinámicos del usuario y del código de verificación
     * en la plantilla Thymeleaf, generando el contenido HTML que posteriormente
     * será utilizado por el servicio de envío de correos.</p>
     *
     * @param userName          nombre del usuario que recibirá el correo.
     * @param verificationCode  código numérico de verificación.
     * @param expirationMinutes tiempo de vigencia del código en minutos.
     * @return contenido HTML generado a partir de la plantilla.
     */
    @Override
    public String renderVerificationEmail(String userName, String verificationCode, int expirationMinutes) {

        log.debug("Iniciando procesamiento de la plantilla de correo de verificación.");

        Context context = new Context();
        context.setVariable("userName", userName);
        context.setVariable("verificationCode", verificationCode);
        context.setVariable("expirationMinutes", expirationMinutes);

        String emailContent = springTemplateEngine.process("verification-email", context);

        log.debug("Plantilla de correo de verificación procesada correctamente.");

        return emailContent;
    }
}
