package com.outingco.identity.repository;

import com.outingco.identity.entity.UserAccessVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserAccessVersionRepository extends JpaRepository<UserAccessVersion, Long> {

    /** Atomic +1 (row created at 1); the row stays locked until the surrounding transaction ends. */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(value = "INSERT INTO user_access_version (user_id, version) VALUES (:userId, 1) "
            + "ON DUPLICATE KEY UPDATE version = version + 1", nativeQuery = true)
    void increment(@Param("userId") Long userId);

    @Query(value = "SELECT COALESCE((SELECT version FROM user_access_version WHERE user_id = :userId), 0)",
            nativeQuery = true)
    long currentVersion(@Param("userId") Long userId);
}
