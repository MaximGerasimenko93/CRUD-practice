package com.club.authservice.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;


public record QrRequest(@NotNull UUID uuid) {

}