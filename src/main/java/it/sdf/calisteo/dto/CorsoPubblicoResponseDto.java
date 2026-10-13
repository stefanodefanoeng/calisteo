package it.sdf.calisteo.dto;

import it.sdf.calisteo.entity.enums.GiornoSettimana;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

public record CorsoPubblicoResponseDto(Long id, String nome, String descrizione,
        LocalDate dataInizio, LocalDate dataFine, LocalTime oraInizio, LocalTime oraFine,
        Set<GiornoSettimana> giorniSettimana, Integer maxPartecipanti) {
}
