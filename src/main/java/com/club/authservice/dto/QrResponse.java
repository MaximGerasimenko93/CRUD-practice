package com.club.authservice.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;


public record QrResponse(@NotNull String name,
                         @NotNull UUID uuid) {

}
