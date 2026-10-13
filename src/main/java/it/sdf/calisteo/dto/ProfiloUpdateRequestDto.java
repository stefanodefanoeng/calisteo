package it.sdf.calisteo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProfiloUpdateRequestDto(
        @NotBlank @Size(max = 100) String nome,
        @NotBlank @Size(max = 100) String cognome) {
}
