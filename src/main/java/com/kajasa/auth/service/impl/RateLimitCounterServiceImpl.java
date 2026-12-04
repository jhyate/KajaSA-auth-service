package com.kajasa.auth.service.impl;

import com.kajasa.auth.config.RateLimitConfigProperties;
import com.kajasa.auth.config.RateLimitProperties;
import com.kajasa.auth.entity.RateLimitCounterEntity;
import com.kajasa.auth.entity.UserEntity;
import com.kajasa.auth.enums.RateLimitCounterAction;
import com.kajasa.auth.exception.ConflictException;
import com.kajasa.auth.exception.ResourceNotFoundException;
import com.kajasa.auth.repository.RateLimitCounterRepository;
import com.kajasa.auth.repository.UserRepository;
import com.kajasa.auth.service.RateLimitCounterService;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación del servicio encargado de administrar los contadores
 * de solicitudes por usuario y tipo de acción.
 *
 * <p>Gestiona las restricciones de frecuencia mediante ventanas de tiempo,
 * tiempos de espera entre solicitudes (cooldown) y límites máximos
 * configurables. Utiliza bloqueos pesimistas y transacciones para
 * garantizar la consistencia de los contadores ante solicitudes concurrentes.</p>
 *
 * @author KajaSA
 * @version 1.0
 * @since 1.0
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class RateLimitCounterServiceImpl implements RateLimitCounterService {

    private final RateLimitCounterRepository rateLimitCounterRepository;

    private final UserRepository userRepository;

    private final RateLimitProperties rateLimitProperties;

    /**
     * Valida si un usuario puede realizar una nueva solicitud según los
     * límites configurados para el tipo de acción indicado.
     *
     * <p>Comprueba el tiempo de espera entre solicitudes (cooldown) y la
     * cantidad máxima de solicitudes permitidas dentro de la ventana
     * configurada. Si no existe un contador previo o la ventana ha expirado,
     * permite continuar con la operación.</p>
     *
     * @param userId identificador único del usuario.
     * @param action tipo de acción cuya frecuencia se desea validar.
     * @throws ResourceNotFoundException si el usuario no existe.
     * @throws ConflictException         si el cooldown permanece activo o se
     *                                   alcanzó el máximo de solicitudes permitido.
     */
    @Transactional
    @Override
    public void validateRequestLimit(UUID userId, RateLimitCounterAction action) {

        log.debug("Iniciando validación de límite de solicitudes. UserId: {}, Action: {}", userId, action);

        Instant now = Instant.now();

        if (userRepository.findByIdForUpdate(userId).isEmpty()) {
            throw new ResourceNotFoundException("No se encontró el usuario solicitado");
        }

        Optional<RateLimitCounterEntity> rateLimitCounter = rateLimitCounterRepository
                .findByUserIdAndActionForUpdate(userId, action);

        if (rateLimitCounter.isEmpty()) {
            log.debug("No existe un contador previo. Se permite la primera solicitud. UserId: {}, Action: {}", userId, action);
            return;
        }

        RateLimitConfigProperties config = getRateLimitConfig(action);

        RateLimitCounterEntity counter = rateLimitCounter.get();

        boolean isCooldownActive = counter.getLastRequestAt()
                .isAfter(now.minus(Duration.ofSeconds(config.cooldownSeconds())));

        if (isCooldownActive) {
            log.warn("Solicitud rechazada por cooldown vigente. UserId: {}, Action: {}", userId, action);
            throw new ConflictException("Debes esperar antes de realizar otra solicitud");
        }

        boolean isWindowActive = counter.getWindowStartedAt()
                .isAfter(now.minus(Duration.ofMinutes(config.windowMinutes())));

        if (!isWindowActive) {
            log.debug("La ventana de solicitudes expiró. UserId: {}, Action: {}", userId, action);
            return;
        }

        if (counter.getRequestCount() >= config.maxRequests()) {
            log.warn("Solicitud rechazada por alcanzar el máximo permitido. UserId: {}, Action: {}", userId, action);
            throw new ConflictException("Se alcanzó el límite de solicitudes permitidas. Inténtalo nuevamente más tarde");
        }

        log.debug("Validación de límite de solicitudes completada. UserId: {}, Action: {}", userId, action);

    }

    /**
     * Registra una solicitud realizada por un usuario y actualiza su
     * contador según el tipo de acción y la ventana de tiempo configurada.
     *
     * <p>Si no existe un contador previo, crea uno nuevo. Si existe y su
     * ventana continúa activa, incrementa la cantidad de solicitudes.
     * Si la ventana expiró, reinicia el contador y establece una nueva
     * ventana de tiempo.</p>
     *
     * @param userId identificador único del usuario.
     * @param action tipo de acción cuya solicitud se desea registrar.
     * @throws ResourceNotFoundException si el usuario no existe.
     */
    @Transactional
    @Override
    public void registerRequest(UUID userId, RateLimitCounterAction action) {

        log.debug("Iniciando registro de solicitud. UserId: {}, Action: {}", userId, action);

        Instant now = Instant.now();

        UserEntity user = userRepository.findByIdForUpdate(userId)
                .orElseThrow(() -> {
                    log.warn("No se encontró el usuario al registrar la solicitud. UserId: {}", userId);
                    return new ResourceNotFoundException(
                            "No fue posible encontrar el registro solicitado"
                    );
                });

        Optional<RateLimitCounterEntity> rateLimitCounter = rateLimitCounterRepository
                .findByUserIdAndActionForUpdate(userId, action);

        RateLimitConfigProperties config = getRateLimitConfig(action);

        if (rateLimitCounter.isEmpty()) {

            log.debug("Creando contador para la primera solicitud. UserId: {}, Action: {}", userId, action);

            RateLimitCounterEntity entity = new RateLimitCounterEntity();
            entity.setUser(user);
            entity.setAction(action);
            entity.setWindowStartedAt(now);
            entity.setRequestCount(1);
            entity.setLastRequestAt(now);

            rateLimitCounterRepository.save(entity);
        } else {

            log.debug("Actualizando contador dentro de la ventana vigente. UserId: {}, Action: {}", userId, action);

            RateLimitCounterEntity entity = rateLimitCounter.get();

            boolean isWindowActive = rateLimitCounter.get().getWindowStartedAt()
                    .isAfter(now.minus(Duration.ofMinutes(config.windowMinutes())));

            if (!isWindowActive) {

                log.debug("Reiniciando contador por expiración de ventana. UserId: {}, Action: {}", userId, action);

                entity.setWindowStartedAt(now);
                entity.setRequestCount(1);
            } else {
                entity.setRequestCount(rateLimitCounter.get().getRequestCount() + 1);
            }

            entity.setLastRequestAt(now);

            rateLimitCounterRepository.save(entity);

        }

        log.debug("Registro de solicitud completado. UserId: {}, Action: {}", userId, action);

    }

    /**
     * Valida y registra una solicitud de un usuario dentro de una única
     * transacción, garantizando la atomicidad de ambas operaciones.
     *
     * <p>Comprueba las restricciones de cooldown y cantidad máxima de
     * solicitudes permitidas. Si la validación es exitosa, registra la
     * solicitud y actualiza el contador correspondiente.</p>
     *
     * @param userId identificador único del usuario.
     * @param action tipo de acción cuya solicitud se desea validar y registrar.
     * @throws ResourceNotFoundException si el usuario no existe.
     * @throws ConflictException         si el cooldown permanece activo o se
     *                                   alcanzó el máximo de solicitudes permitido.
     */
    @Transactional
    @Override
    public void validateAndRegisterRequest(UUID userId, RateLimitCounterAction action) {
        log.debug("Iniciando validación y registro de solicitud. UserId: {}, Action: {}", userId, action);

        validateRequestLimit(userId, action);
        registerRequest(userId, action);

        log.debug("Validación y registro de solicitud completados. UserId: {}, Action: {}", userId, action);
    }

    /**
     * Obtiene la configuración de límites de solicitudes correspondiente
     * al tipo de acción recibido.
     *
     * @param action tipo de acción que se desea validar.
     * @return configuración de límites de solicitudes correspondiente.
     */
    private RateLimitConfigProperties getRateLimitConfig(RateLimitCounterAction action) {

        return switch (action) {
            case EMAIL_CODE_REQUEST -> rateLimitProperties.emailCode();
            case PASSWORD_RESET_REQUEST -> rateLimitProperties.passwordReset();
        };
    }
}
