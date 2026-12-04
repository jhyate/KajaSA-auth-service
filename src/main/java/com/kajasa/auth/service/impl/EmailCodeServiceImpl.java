package com.kajasa.auth.service.impl;

import com.kajasa.auth.config.EmailCodeProperties;
import com.kajasa.auth.entity.EmailCodeEntity;
import com.kajasa.auth.entity.UserEntity;
import com.kajasa.auth.enums.EmailCodeStatus;
import com.kajasa.auth.enums.RateLimitCounterAction;
import com.kajasa.auth.enums.UserStatus;
import com.kajasa.auth.event.VerificationEmailEvent;
import com.kajasa.auth.exception.ConflictException;
import com.kajasa.auth.exception.ResourceNotFoundException;
import com.kajasa.auth.repository.EmailCodeRepository;
import com.kajasa.auth.repository.UserRepository;
import com.kajasa.auth.security.HmacService;
import com.kajasa.auth.service.EmailCodeService;
import com.kajasa.auth.service.RateLimitCounterService;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
public class EmailCodeServiceImpl implements EmailCodeService {

    private final EmailCodeRepository emailCodeRepository;

    private final UserRepository userRepository;

    private final HmacService hmacService;

    private final RateLimitCounterService rateLimitCounterService;

    private final EmailCodeProperties emailCodeProperties;

    private final ApplicationEventPublisher applicationEventPublisher;

    private final SecureRandom secureRandom = new SecureRandom();

    /**
     * Genera y envía un código de verificación al correo electrónico del usuario.
     *
     * <p>Valida que el usuario exista y se encuentre pendiente de verificación,
     * comprueba los límites de solicitudes permitidas, genera un código numérico
     * seguro y almacena su representación HMAC-SHA-256.</p>
     *
     * <p>Si el usuario ya tiene un registro de verificación, este se actualiza.
     * De lo contrario, se crea un nuevo registro asociado al usuario.</p>
     *
     * @param userId identificador único del usuario al que se enviará el código.
     * @throws ResourceNotFoundException si el usuario no existe o no está
     *                                   pendiente de verificación.
     * @throws ConflictException         si se excede el límite de solicitudes permitido.
     */
    @Transactional
    @Override
    public void sendVerificationCode(UUID userId) {

        log.debug("Inicia el proceso de generación del código: {}", userId);

        UserEntity user = userRepository.findByIdAndStatus(userId, UserStatus.PENDING_VERIFICATION)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No fue posible encontrar el registro solicitado."
                ));

        rateLimitCounterService.validateAndRegisterRequest(userId, RateLimitCounterAction.EMAIL_CODE_REQUEST);

        StringBuilder codeBuilder = new StringBuilder();

        for (int i = 0; i < emailCodeProperties.length(); i++) {
            int digit = secureRandom.nextInt(10);
            codeBuilder.append(digit);
        }

        String code = codeBuilder.toString();

        log.debug("Código generado para el usuario: {}", userId);

        String hmac = hmacService.generateHmac(code);

        Optional<EmailCodeEntity> emailCode = emailCodeRepository.findByUserId(userId);
        boolean isNewRecord = emailCode.isEmpty();

        EmailCodeEntity emailCodeEntity = emailCode.orElseGet(() -> {
            EmailCodeEntity entity = new EmailCodeEntity();
            entity.setUser(user);
            return entity;
        });

        emailCodeEntity.setCodeHmac(hmac);
        emailCodeEntity.setAttempts(0);
        emailCodeEntity.setMaxAttempts(emailCodeProperties.maxAttempts());
        emailCodeEntity.setStatus(EmailCodeStatus.ACTIVE);
        emailCodeEntity.setExpireAt(Instant.now().plus(Duration.ofMinutes(emailCodeProperties.expirationMinutes())));

        log.debug(
                "Registro de código de verificación {} correctamente para el usuario: {}",
                isNewRecord ? "creado" : "actualizado",
                userId
        );

        emailCodeRepository.save(emailCodeEntity);

        applicationEventPublisher.publishEvent(
                new VerificationEmailEvent(
                        user.getEmail(),
                        code,
                        emailCodeProperties.expirationMinutes()));

    }

    @Override
    public void verifyEmailCode(UUID userId, String code) {

        log.debug("Inicia el proceso de verificación del código USER: {}", userId);

        UserEntity user = userRepository.findByIdAndStatusForUpdate(userId, UserStatus.PENDING_VERIFICATION)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No fue posible encontrar el registro solicitado."
                ));

        EmailCodeEntity emailCodeEntity = emailCodeRepository.findByUserIdAndStatusForUpdate(userId, EmailCodeStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No fue posible encontrar el registro solicitado."
                ));

        if (emailCodeEntity.getExpireAt().isBefore(Instant.now())) {
            emailCodeEntity.setStatus(EmailCodeStatus.EXPIRED);
            emailCodeRepository.save(emailCodeEntity);

            log.debug("El código de verificación ha expirado para el usuario: {}", userId);

            throw new ConflictException("El código de verificación ha expirado.");
        }

        if (hmacService.verifyHmac(emailCodeEntity.getCodeHmac(), code)) {

        }

    }
}
