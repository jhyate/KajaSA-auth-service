package com.kajasa.auth.service;

import com.kajasa.auth.enums.RateLimitCounterAction;
import java.util.UUID;

/**
 * Servicio encargado de controlar los límites de solicitudes
 * de las operaciones sensibles de autenticación.
 * Administra los contadores por usuario y acción, las ventanas
 * de tiempo y los intervalos mínimos entre solicitudes.
 */
public interface RateLimitCounterService {

    void validateRequestLimit(UUID userId, RateLimitCounterAction action);

    void registerRequest(UUID userId, RateLimitCounterAction action);

    void validateAndRegisterRequest(UUID userId, RateLimitCounterAction action);
}
