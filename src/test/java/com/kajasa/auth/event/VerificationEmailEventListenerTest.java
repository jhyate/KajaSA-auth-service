
package com.kajasa.auth.event;

import com.kajasa.auth.config.VerificationMailProperties;
import com.kajasa.auth.exception.EmailSendingException;
import com.kajasa.auth.service.EmailService;
import com.kajasa.auth.service.EmailTemplateService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VerificationEmailEventListenerTest {

    private static final String RECIPIENT = "usuario@kajasa.com";
    private static final String USER_NAME = "Carlos";
    private static final String VERIFICATION_CODE = "123456";
    private static final int EXPIRATION_MINUTES = 10;
    private static final String EMAIL_SUBJECT = "Verifica tu cuenta KajaSA";
    private static final String HTML_CONTENT =
            "<html><body>Correo de verificación KajaSA</body></html>";

    @Mock
    private EmailTemplateService emailTemplateService;

    @Mock
    private EmailService emailService;

    @Mock
    private VerificationMailProperties mailProperties;

    @InjectMocks
    private VerificationEmailEventListener verificationEmailEventListener;

    private VerificationEmailEvent verificationEmailEvent;

    @BeforeEach
    void setUp() {
        verificationEmailEvent = new VerificationEmailEvent(
                RECIPIENT,
                USER_NAME,
                VERIFICATION_CODE,
                EXPIRATION_MINUTES
        );
    }

    @Test
    @DisplayName("Debe generar la plantilla y enviar el correo correctamente")
    void shouldRenderTemplateAndSendVerificationEmail() {

        when(emailTemplateService.renderVerificationEmail(
                USER_NAME,
                VERIFICATION_CODE,
                EXPIRATION_MINUTES
        )).thenReturn(HTML_CONTENT);

        when(mailProperties.subject()).thenReturn(EMAIL_SUBJECT);

        verificationEmailEventListener.handleVerificationEmail(
                verificationEmailEvent
        );

        verify(emailTemplateService).renderVerificationEmail(
                USER_NAME,
                VERIFICATION_CODE,
                EXPIRATION_MINUTES
        );

        verify(mailProperties).subject();

        verify(emailService).sendEmail(
                RECIPIENT,
                EMAIL_SUBJECT,
                HTML_CONTENT
        );
    }

    @Test
    @DisplayName("No debe propagar la excepción si falla el envío del correo")
    void shouldHandleEmailSendingException() {

        when(emailTemplateService.renderVerificationEmail(
                USER_NAME,
                VERIFICATION_CODE,
                EXPIRATION_MINUTES
        )).thenReturn(HTML_CONTENT);

        when(mailProperties.subject()).thenReturn(EMAIL_SUBJECT);

        doThrow(new EmailSendingException(
                "No fue posible enviar el correo electrónico.",
                new RuntimeException("Error SMTP")
        )).when(emailService).sendEmail(
                RECIPIENT,
                EMAIL_SUBJECT,
                HTML_CONTENT
        );

        assertDoesNotThrow(() ->
                verificationEmailEventListener.handleVerificationEmail(
                        verificationEmailEvent
                )
        );

        verify(emailTemplateService).renderVerificationEmail(
                USER_NAME,
                VERIFICATION_CODE,
                EXPIRATION_MINUTES
        );

        verify(emailService).sendEmail(
                RECIPIENT,
                EMAIL_SUBJECT,
                HTML_CONTENT
        );
    }

    @Test
    @DisplayName("No debe enviar el correo si falla la generación de la plantilla")
    void shouldNotSendEmailWhenTemplateGenerationFails() {

        when(emailTemplateService.renderVerificationEmail(
                USER_NAME,
                VERIFICATION_CODE,
                EXPIRATION_MINUTES
        )).thenThrow(new EmailSendingException(
                "No fue posible generar el contenido del correo.",
                new RuntimeException("Error de plantilla")
        ));

        assertDoesNotThrow(() ->
                verificationEmailEventListener.handleVerificationEmail(
                        verificationEmailEvent
                )
        );

        verify(emailTemplateService).renderVerificationEmail(
                USER_NAME,
                VERIFICATION_CODE,
                EXPIRATION_MINUTES
        );

        verify(emailService, never()).sendEmail(
                RECIPIENT,
                EMAIL_SUBJECT,
                HTML_CONTENT
        );

        verifyNoInteractions(mailProperties);
    }
}
