package com.kajasa.auth.repository;

import com.kajasa.auth.entity.UserEntity;
import com.kajasa.auth.enums.UserStatus;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Repositorio encargado de gestionar las operaciones de persistencia
 * y consulta de usuarios registrados en KajaSA.
 * Permite acceder a los usuarios mediante su identificador
 * y dirección de correo electrónico.
 */
@Repository
public interface UserRepository extends JpaRepository<UserEntity, UUID> {

    Optional<UserEntity> findByEmail(String email);

    boolean existsByEmail(String email);

    Optional<UserEntity> findByIdAndStatus(UUID userId, UserStatus status);

    /**
     * Busca un usuario por su identificador único aplicando un bloqueo
     * pesimista de escritura sobre el registro encontrado.
     * <p>
     * Este bloqueo permite sincronizar operaciones concurrentes que necesiten
     * consultar o crear recursos asociados al usuario, evitando que varias
     * transacciones ejecuten simultáneamente dichas operaciones.
     * <p>
     * El method debe invocarse dentro de una transacción activa.
     *
     * @param userId identificador único del usuario.
     * @return un Optional con el usuario encontrado, o vacío si no existe.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
                SELECT user
                FROM UserEntity user
                WHERE user.id = :userId
            """)
    Optional<UserEntity> findByIdForUpdate(@Param("userId") UUID userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
                SELECT user
                FROM UserEntity user
                WHERE user.id = :userId AND user.status = :status
            """)
    Optional<UserEntity> findByIdAndStatusForUpdate(@Param("userId") UUID userId, @Param("status") UserStatus status);

}
