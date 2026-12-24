package com.club.authservice.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PersonRequest(@NotBlank
                            @Size(max = 100)
                            String name,

                            @NotNull
                            @Min(18)
                            Integer age,

                            @NotNull
                            Boolean sober) {
}
