package it.sdf.calisteo.dto;

import java.util.List;

public record OrfaniResponseDto(
        List<CorsoResponseDto> corsi,
        List<LezioneResponseDto> lezioni,
        List<SchedaAllenamentoResponseDto> schede) {
}
