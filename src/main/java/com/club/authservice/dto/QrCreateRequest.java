package com.club.authservice.dto;

import jakarta.validation.constraints.NotNull;

public record QrCreateRequest(@NotNull Long personId) {
}
