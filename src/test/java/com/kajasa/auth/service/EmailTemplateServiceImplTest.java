
package com.kajasa.auth.service;

import com.kajasa.auth.service.impl.EmailTemplateServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmailTemplateServiceImplTest {

    private static final String USER_NAME = "Carlos";
    private static final String VERIFICATION_CODE = "123456";
    private static final int EXPIRATION_MINUTES = 10;

    private static final String EXPECTED_HTML =
            "<html><body>Correo de verificación KajaSA</body></html>";

    @Mock
    private SpringTemplateEngine springTemplateEngine;

    @InjectMocks
    private EmailTemplateServiceImpl emailTemplateService;

    @Test
    void shouldReturnRenderedVerificationEmail() {
        when(springTemplateEngine.process(
                eq("email-verification"),
                any(Context.class)
        )).thenReturn(EXPECTED_HTML);

        String result = emailTemplateService.renderVerificationEmail(
                USER_NAME,
                VERIFICATION_CODE,
                EXPIRATION_MINUTES
        );

        assertEquals(EXPECTED_HTML, result);
    }

    @Test
    void shouldUseCorrectTemplateName() {
        when(springTemplateEngine.process(
                eq("email-verification"),
                any(Context.class)
        )).thenReturn(EXPECTED_HTML);

        emailTemplateService.renderVerificationEmail(
                USER_NAME,
                VERIFICATION_CODE,
                EXPIRATION_MINUTES
        );

        verify(springTemplateEngine).process(
                eq("email-verification"),
                any(Context.class)
        );
    }

    @Test
    void shouldIncludeUserNameInTemplateContext() {
        when(springTemplateEngine.process(
                any(String.class),
                any(Context.class)
        )).thenReturn(EXPECTED_HTML);

        emailTemplateService.renderVerificationEmail(
                USER_NAME,
                VERIFICATION_CODE,
                EXPIRATION_MINUTES
        );

        ArgumentCaptor<Context> contextCaptor =
                ArgumentCaptor.forClass(Context.class);

        verify(springTemplateEngine).process(
                eq("email-verification"),
                contextCaptor.capture()
        );

        assertEquals(
                USER_NAME,
                contextCaptor.getValue().getVariable("userName")
        );
    }

    @Test
    void shouldIncludeVerificationCodeAndExpirationInTemplateContext() {
        when(springTemplateEngine.process(
                any(String.class),
                any(Context.class)
        )).thenReturn(EXPECTED_HTML);

        emailTemplateService.renderVerificationEmail(
                USER_NAME,
                VERIFICATION_CODE,
                EXPIRATION_MINUTES
        );

        ArgumentCaptor<Context> contextCaptor =
                ArgumentCaptor.forClass(Context.class);

        verify(springTemplateEngine).process(
                eq("email-verification"),
                contextCaptor.capture()
        );

        Context context = contextCaptor.getValue();

        assertAll(
                () -> assertEquals(
                        VERIFICATION_CODE,
                        context.getVariable("verificationCode")
                ),
                () -> assertEquals(
                        EXPIRATION_MINUTES,
                        context.getVariable("expirationMinutes")
                )
        );
    }
}
