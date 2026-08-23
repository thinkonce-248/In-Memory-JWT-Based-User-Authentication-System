package com.example.machinetest.repository;

import com.example.machinetest.entity.RevokedToken;
import java.time.Instant;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RevokedTokenRepository extends JpaRepository<RevokedToken, UUID> {

    boolean existsByTokenHash(String tokenHash);

    void deleteByExpiresAtBefore(Instant instant);
}