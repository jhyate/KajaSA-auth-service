package com.kajasa.auth.service;

import com.kajasa.auth.config.EmailCodeRateLimitProperties;
import com.kajasa.auth.config.RateLimitProperties;
import com.kajasa.auth.entity.RateLimitCounterEntity;
import com.kajasa.auth.entity.UserEntity;
import com.kajasa.auth.enums.RateLimitCounterAction;
import com.kajasa.auth.exception.ConflictException;
import com.kajasa.auth.exception.ResourceNotFoundException;
import com.kajasa.auth.repository.RateLimitCounterRepository;
import com.kajasa.auth.repository.UserRepository;
import com.kajasa.auth.service.impl.RateLimitCounterServiceImpl;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class RateLimitCounterServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RateLimitCounterRepository rateLimitCounterRepository;

    @Mock
    private RateLimitProperties rateLimitProperties;

    @InjectMocks
    private RateLimitCounterServiceImpl rateLimitCounterService;

    private UUID userId;
    private UserEntity user;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();

        user = new UserEntity();
        user.setId(userId);
    }

    @Test
    void validateRequestLimit_shouldThrowResourceNotFoundException_whenUserDoesNotExist() {

        when(userRepository.findByIdForUpdate(userId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> rateLimitCounterService.validateRequestLimit(
                        userId,
                        RateLimitCounterAction.EMAIL_CODE_REQUEST
                )
        );

        verify(userRepository).findByIdForUpdate(userId);

        verifyNoInteractions(rateLimitCounterRepository);
    }

    @Test
    void validateRequestLimit_shouldAllowRequest_whenCounterDoesNotExist() {

        when(userRepository.findByIdForUpdate(userId))
                .thenReturn(Optional.of(user));

        when(rateLimitCounterRepository.findByUserIdAndActionForUpdate(
                userId,
                RateLimitCounterAction.EMAIL_CODE_REQUEST
        )).thenReturn(Optional.empty());

        assertDoesNotThrow(() ->
                rateLimitCounterService.validateRequestLimit(
                        userId,
                        RateLimitCounterAction.EMAIL_CODE_REQUEST
                )
        );

        verify(userRepository).findByIdForUpdate(userId);

        verify(rateLimitCounterRepository)
                .findByUserIdAndActionForUpdate(
                        userId,
                        RateLimitCounterAction.EMAIL_CODE_REQUEST
                );

        verify(rateLimitCounterRepository, never())
                .save(any(RateLimitCounterEntity.class));
    }

    @Test
    void validateRequestLimit_shouldThrowConflictException_whenCooldownIsActive() {

        int cooldownSeconds = 60;

        RateLimitCounterEntity counter = createCounter(
                Instant.now().minusSeconds(10),
                Instant.now().minusSeconds(10),
                1
        );

        when(userRepository.findByIdForUpdate(userId))
                .thenReturn(Optional.of(user));

        when(rateLimitCounterRepository.findByUserIdAndActionForUpdate(
                userId,
                RateLimitCounterAction.EMAIL_CODE_REQUEST
        )).thenReturn(Optional.of(counter));

        when(rateLimitProperties.emailCode())
                .thenReturn(new EmailCodeRateLimitProperties(
                        cooldownSeconds, 5, 60
                ));

        assertThrows(
                ConflictException.class,
                () -> rateLimitCounterService.validateRequestLimit(
                        userId,
                        RateLimitCounterAction.EMAIL_CODE_REQUEST
                )
        );

        verify(rateLimitCounterRepository)
                .findByUserIdAndActionForUpdate(
                        userId,
                        RateLimitCounterAction.EMAIL_CODE_REQUEST
                );
    }

    @Test
    void validateRequestLimit_shouldAllowRequest_whenWindowHasExpired() {

        RateLimitCounterEntity counter = createCounter(
                Instant.now().minus(Duration.ofHours(2)),
                Instant.now().minus(Duration.ofHours(2)),
                5
        );

        when(userRepository.findByIdForUpdate(userId))
                .thenReturn(Optional.of(user));

        when(rateLimitCounterRepository.findByUserIdAndActionForUpdate(
                userId,
                RateLimitCounterAction.EMAIL_CODE_REQUEST
        )).thenReturn(Optional.of(counter));

        when(rateLimitProperties.emailCode())
                .thenReturn(new EmailCodeRateLimitProperties(
                        60, 5, 60
                ));

        assertDoesNotThrow(() ->
                rateLimitCounterService.validateRequestLimit(
                        userId,
                        RateLimitCounterAction.EMAIL_CODE_REQUEST
                )
        );
    }

    @Test
    void validateRequestLimit_shouldThrowConflictException_whenMaxRequestsReached() {

        RateLimitCounterEntity counter = createCounter(
                Instant.now().minusSeconds(120),
                Instant.now().minusSeconds(120),
                5
        );

        when(userRepository.findByIdForUpdate(userId))
                .thenReturn(Optional.of(user));

        when(rateLimitCounterRepository.findByUserIdAndActionForUpdate(
                userId,
                RateLimitCounterAction.EMAIL_CODE_REQUEST
        )).thenReturn(Optional.of(counter));

        when(rateLimitProperties.emailCode())
                .thenReturn(new EmailCodeRateLimitProperties(
                        60, 5, 60
                ));

        assertThrows(
                ConflictException.class,
                () -> rateLimitCounterService.validateRequestLimit(
                        userId,
                        RateLimitCounterAction.EMAIL_CODE_REQUEST
                )
        );
    }

    @Test
    void validateRequestLimit_shouldAllowRequest_whenMaxRequestsNotReached() {

        RateLimitCounterEntity counter = createCounter(
                Instant.now().minusSeconds(120),
                Instant.now().minusSeconds(120),
                2
        );

        when(userRepository.findByIdForUpdate(userId))
                .thenReturn(Optional.of(user));

        when(rateLimitCounterRepository.findByUserIdAndActionForUpdate(
                userId,
                RateLimitCounterAction.EMAIL_CODE_REQUEST
        )).thenReturn(Optional.of(counter));

        when(rateLimitProperties.emailCode())
                .thenReturn(new EmailCodeRateLimitProperties(
                        60, 5, 60
                ));

        assertDoesNotThrow(() ->
                rateLimitCounterService.validateRequestLimit(
                        userId,
                        RateLimitCounterAction.EMAIL_CODE_REQUEST
                )
        );
    }

    @Test
    void registerRequest_shouldThrowResourceNotFoundException_whenUserDoesNotExist() {

        when(userRepository.findByIdForUpdate(userId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> rateLimitCounterService.registerRequest(
                        userId,
                        RateLimitCounterAction.EMAIL_CODE_REQUEST
                )
        );

        verify(userRepository).findByIdForUpdate(userId);

        verifyNoInteractions(rateLimitCounterRepository);
    }

    @Test
    void registerRequest_shouldCreateCounter_whenCounterDoesNotExist() {

        when(userRepository.findByIdForUpdate(userId))
                .thenReturn(Optional.of(user));

        when(rateLimitCounterRepository.findByUserIdAndActionForUpdate(
                userId,
                RateLimitCounterAction.EMAIL_CODE_REQUEST
        )).thenReturn(Optional.empty());

        rateLimitCounterService.registerRequest(
                userId,
                RateLimitCounterAction.EMAIL_CODE_REQUEST
        );

        ArgumentCaptor<RateLimitCounterEntity> captor =
                ArgumentCaptor.forClass(RateLimitCounterEntity.class);

        verify(rateLimitCounterRepository).save(captor.capture());

        RateLimitCounterEntity savedCounter = captor.getValue();

        assertEquals(user, savedCounter.getUser());

        assertEquals(
                RateLimitCounterAction.EMAIL_CODE_REQUEST,
                savedCounter.getAction()
        );

        assertEquals(1, savedCounter.getRequestCount());

        assertNotNull(savedCounter.getWindowStartedAt());

        assertNotNull(savedCounter.getLastRequestAt());
    }

    @Test
    void registerRequest_shouldIncrementCounter_whenWindowIsActive() {

        UUID counterId = UUID.randomUUID();

        RateLimitCounterEntity counter = createCounter(
                Instant.now().minusSeconds(120),
                Instant.now().minusSeconds(120),
                2
        );

        counter.setId(counterId);

        when(userRepository.findByIdForUpdate(userId))
                .thenReturn(Optional.of(user));

        when(rateLimitCounterRepository.findByUserIdAndActionForUpdate(
                userId,
                RateLimitCounterAction.EMAIL_CODE_REQUEST
        )).thenReturn(Optional.of(counter));

        when(rateLimitProperties.emailCode())
                .thenReturn(new EmailCodeRateLimitProperties(
                        60, 5, 60
                ));

        rateLimitCounterService.registerRequest(
                userId,
                RateLimitCounterAction.EMAIL_CODE_REQUEST
        );

        ArgumentCaptor<RateLimitCounterEntity> captor =
                ArgumentCaptor.forClass(RateLimitCounterEntity.class);

        verify(rateLimitCounterRepository).save(captor.capture());

        RateLimitCounterEntity savedCounter = captor.getValue();

        assertEquals(counterId, savedCounter.getId());

        assertEquals(3, savedCounter.getRequestCount());

        assertNotNull(savedCounter.getLastRequestAt());
    }

    @Test
    void registerRequest_shouldResetCounter_whenWindowHasExpired() {

        UUID counterId = UUID.randomUUID();

        RateLimitCounterEntity counter = createCounter(
                Instant.now().minus(Duration.ofHours(2)),
                Instant.now().minus(Duration.ofHours(2)),
                5
        );

        counter.setId(counterId);

        Instant previousWindow = counter.getWindowStartedAt();

        when(userRepository.findByIdForUpdate(userId))
                .thenReturn(Optional.of(user));

        when(rateLimitCounterRepository.findByUserIdAndActionForUpdate(
                userId,
                RateLimitCounterAction.EMAIL_CODE_REQUEST
        )).thenReturn(Optional.of(counter));

        when(rateLimitProperties.emailCode())
                .thenReturn(new EmailCodeRateLimitProperties(
                        60, 5, 60
                ));

        rateLimitCounterService.registerRequest(
                userId,
                RateLimitCounterAction.EMAIL_CODE_REQUEST
        );

        ArgumentCaptor<RateLimitCounterEntity> captor =
                ArgumentCaptor.forClass(RateLimitCounterEntity.class);

        verify(rateLimitCounterRepository).save(captor.capture());

        RateLimitCounterEntity savedCounter = captor.getValue();

        assertEquals(counterId, savedCounter.getId());

        assertEquals(1, savedCounter.getRequestCount());

        assertTrue(savedCounter.getWindowStartedAt().isAfter(previousWindow));
    }

    private RateLimitCounterEntity createCounter(
            Instant windowStartedAt,
            Instant lastRequestAt,
            int requestCount
    ) {

        RateLimitCounterEntity counter = new RateLimitCounterEntity();

        counter.setId(UUID.randomUUID());
        counter.setUser(user);
        counter.setAction(RateLimitCounterAction.EMAIL_CODE_REQUEST);
        counter.setWindowStartedAt(windowStartedAt);
        counter.setLastRequestAt(lastRequestAt);
        counter.setRequestCount(requestCount);

        return counter;
    }

}
