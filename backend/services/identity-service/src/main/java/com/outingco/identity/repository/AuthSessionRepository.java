package com.outingco.identity.repository;

import com.outingco.identity.entity.AuthSession;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AuthSessionRepository extends JpaRepository<AuthSession, String> {

    /** Locks the session row so a refresh (rotation) cannot race another refresh or a revocation. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from AuthSession s where s.refreshTokenHash = :hash")
    Optional<AuthSession> findByRefreshTokenHashForUpdate(@Param("hash") String refreshTokenHash);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from AuthSession s where s.id = :id")
    Optional<AuthSession> findByIdForUpdate(@Param("id") String id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from AuthSession s where s.previousRefreshTokenHash = :hash")
    Optional<AuthSession> findByPreviousRefreshTokenHashForUpdate(@Param("hash") String previousRefreshTokenHash);

    @Query("select s from AuthSession s where s.userId = :userId and s.revokedAt is null and s.expiresAt > :now")
    List<AuthSession> findOpenByUser(@Param("userId") Long userId, @Param("now") Instant now);

    @Query("select s from AuthSession s where s.loginAccountId = :accountId and s.revokedAt is null and s.expiresAt > :now")
    List<AuthSession> findOpenByLoginAccount(@Param("accountId") Long loginAccountId, @Param("now") Instant now);
}
