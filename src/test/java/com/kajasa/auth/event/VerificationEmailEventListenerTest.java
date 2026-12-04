package com.kajasa.auth.event;

import com.kajasa.auth.service.EmailService;
import com.kajasa.auth.service.EmailTemplateService;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class VerificationEmailEventListenerTest {

    @Mock
    EmailTemplateService emailTemplateService;

    @Mock
    EmailService emailService;

    @InjectMocks
    VerificationEmailEventListener verificationEmailEventListener;


}
