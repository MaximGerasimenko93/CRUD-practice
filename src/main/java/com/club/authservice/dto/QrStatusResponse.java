package com.club.authservice.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record QrStatusResponse(Long id,
                               UUID uuid,
                               Long personId,
                               LocalDateTime createdAt,
                               LocalDateTime usedAt) {
}
