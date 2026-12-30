package com.club.authservice.dto;

import jakarta.validation.constraints.NotNull;

public record QrUpdateRequest(@NotNull Long id) {
}
