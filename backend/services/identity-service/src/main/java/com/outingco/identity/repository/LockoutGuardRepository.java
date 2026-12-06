package com.outingco.identity.repository;

import com.outingco.identity.entity.LockoutGuard;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LockoutGuardRepository extends JpaRepository<LockoutGuard, Byte> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select g from LockoutGuard g where g.id = :id")
    Optional<LockoutGuard> lock(@Param("id") Byte id);
}
