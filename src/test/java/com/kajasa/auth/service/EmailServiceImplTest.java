
package com.kajasa.auth.service;

import com.kajasa.auth.config.MailProperties;
import com.kajasa.auth.exception.EmailSendingException;
import com.kajasa.auth.service.impl.EmailServiceImpl;
import jakarta.mail.Address;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import java.util.Properties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmailServiceImplTest {

    private static final String SENDER = "no-reply@kajasa.com";
    private static final String RECIPIENT = "usuario@example.com";
    private static final String SUBJECT = "Verificación de correo";
    private static final String BODY = "<html><body>Tu código es 123456</body></html>";

    @Mock
    private JavaMailSender javaMailSender;

    @Mock
    private MailProperties mailProperties;

    @InjectMocks
    private EmailServiceImpl emailService;

    private MimeMessage mimeMessage;

    @BeforeEach
    void setUp() throws Exception {
        Session session = Session.getInstance(new Properties());
        mimeMessage = new MimeMessage(session);

        when(javaMailSender.createMimeMessage()).thenReturn(mimeMessage);
        when(mailProperties.from()).thenReturn(SENDER);
    }

    @Test
    void shouldSendEmailSuccessfully() {
        assertDoesNotThrow(() ->
                emailService.sendEmail(RECIPIENT, SUBJECT, BODY)
        );

        verify(javaMailSender).send(mimeMessage);
    }

    @Test
    void shouldUseConfiguredSenderAddress() throws Exception {
        emailService.sendEmail(RECIPIENT, SUBJECT, BODY);

        assertEquals(SENDER, mimeMessage.getFrom()[0].toString());
        verify(mailProperties).from();
    }

    @Test
    void shouldSetCorrectRecipient() throws Exception {
        emailService.sendEmail(RECIPIENT, SUBJECT, BODY);

        assertEquals(RECIPIENT, mimeMessage.getAllRecipients()[0].toString());
    }

    @Test
    void shouldSetCorrectSubject() throws Exception {
        emailService.sendEmail(RECIPIENT, SUBJECT, BODY);

        assertEquals(SUBJECT, mimeMessage.getSubject());
    }

    @Test
    void shouldThrowEmailSendingExceptionWhenMessageConfigurationFails()
            throws Exception {

        MimeMessage failingMessage = new MimeMessage(
                Session.getInstance(new Properties())
        ) {
            @Override
            public void setFrom(Address address) throws MessagingException {
                throw new MessagingException("Error al configurar el remitente");
            }
        };

        when(javaMailSender.createMimeMessage()).thenReturn(failingMessage);

        EmailSendingException exception = assertThrows(
                EmailSendingException.class,
                () -> emailService.sendEmail(RECIPIENT, SUBJECT, BODY)
        );

        assertInstanceOf(MessagingException.class, exception.getCause());
        verify(javaMailSender, never()).send(any(MimeMessage.class));
    }

    @Test
    void shouldThrowEmailSendingExceptionWhenSmtpFails() {
        MailSendException smtpException =
                new MailSendException("Error simulado del servidor SMTP");

        doThrow(smtpException)
                .when(javaMailSender)
                .send(mimeMessage);

        assertThrows(
                EmailSendingException.class,
                () -> emailService.sendEmail(RECIPIENT, SUBJECT, BODY)
        );
    }

    @Test
    void shouldPreserveOriginalExceptionAsCauseWhenSmtpFails() {
        MailSendException smtpException =
                new MailSendException("Error simulado del servidor SMTP");

        doThrow(smtpException)
                .when(javaMailSender)
                .send(mimeMessage);

        EmailSendingException exception = assertThrows(
                EmailSendingException.class,
                () -> emailService.sendEmail(RECIPIENT, SUBJECT, BODY)
        );

        assertSame(smtpException, exception.getCause());
    }
}
