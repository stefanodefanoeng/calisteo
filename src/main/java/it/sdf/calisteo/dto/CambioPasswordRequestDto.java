package it.sdf.calisteo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CambioPasswordRequestDto(
        @NotBlank @Size(min = 8, max = 72) String passwordAttuale,
        @NotBlank @Size(min = 8, max = 72) String nuovaPassword) {
}
