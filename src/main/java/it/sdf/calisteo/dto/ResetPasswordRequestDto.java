package it.sdf.calisteo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ResetPasswordRequestDto(@NotBlank @Size(min = 8, max = 72) String nuovaPassword) {
}
