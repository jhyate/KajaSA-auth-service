package com.kajasa.auth.repository;

import com.kajasa.auth.entity.RateLimitCounterEntity;
import com.kajasa.auth.enums.RateLimitCounterAction;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Repositorio encargado de gestionar los contadores de solicitudes
 * utilizados para aplicar límites de frecuencia por usuario y acción.
 * Permite consultar y actualizar las ventanas de tiempo y cantidades
 * de solicitudes registradas.
 */
@Repository
public interface RateLimitCounterRepository extends JpaRepository<RateLimitCounterEntity, UUID> {

    Optional<RateLimitCounterEntity> findByUserIdAndAction(UUID userId, RateLimitCounterAction action);

    /**
     * Busca el contador de solicitudes de un usuario para una acción específica,
     * aplicando un bloqueo pesimista de escritura sobre el registro encontrado.
     * <p>
     * Este bloqueo evita que otras transacciones modifiquen simultáneamente
     * el mismo contador mientras se ejecuta la operación actual.
     * <p>
     * El méthod debe invocarse dentro de una transacción activa.
     *
     * @param userId identificador único del usuario.
     * @param action tipo de acción que se desea consultar.
     * @return un Optional con el contador encontrado, o vacío si no existe.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
                SELECT counter
                FROM RateLimitCounterEntity counter
                WHERE counter.user.id = :userId
                  AND counter.action = :action
            """)
    Optional<RateLimitCounterEntity> findByUserIdAndActionForUpdate(
            @Param("userId") UUID userId,
            @Param("action") RateLimitCounterAction action
    );

}
