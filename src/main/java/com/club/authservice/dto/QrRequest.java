package com.club.authservice.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

@NotNull
public record QrRequest(UUID uuid) {

}
