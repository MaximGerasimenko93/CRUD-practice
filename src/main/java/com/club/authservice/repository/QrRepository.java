package com.club.authservice.repository;

import com.club.authservice.entity.Qr;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface QrRepository extends JpaRepository<Qr, Long> {

    @Query("SELECT q FROM Qr q WHERE q.uuid = :uuid")
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Qr> findByUuid(@Param("uuid")UUID uuid);

    Optional<Qr> findByPersonIdAndUsedAtIsNull(Long personId);
}
