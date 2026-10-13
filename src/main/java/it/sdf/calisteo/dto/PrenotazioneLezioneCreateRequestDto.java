package it.sdf.calisteo.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PrenotazioneLezioneCreateRequestDto(@NotNull @Positive Long lezioneId) {
}
