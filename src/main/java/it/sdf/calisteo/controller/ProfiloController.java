package it.sdf.calisteo.controller;

import it.sdf.calisteo.dto.AbbonamentoResponseDto;
import it.sdf.calisteo.dto.AllenamentoEsercizioResponseDto;
import it.sdf.calisteo.dto.EsercizioResponseDto;
import it.sdf.calisteo.dto.ProfiloUpdateRequestDto;
import it.sdf.calisteo.dto.PrenotazioneLezioneResponseDto;
import it.sdf.calisteo.dto.SchedaAllenamentoResponseDto;
import it.sdf.calisteo.dto.UtenteResponseDto;
import it.sdf.calisteo.service.AuthenticatedActor;
import it.sdf.calisteo.service.ProfiloService;
import it.sdf.calisteo.service.UtenteService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/profilo")
@SecurityRequirement(name = "bearerAuth")
public class ProfiloController {

    private final UtenteService users;
    private final ProfiloService profile;

    public ProfiloController(UtenteService users, ProfiloService profile) {
        this.users = users;
        this.profile = profile;
    }

    @GetMapping
    public UtenteResponseDto getProfile() {
        return users.getById(AuthenticatedActor.requireId());
    }

    @PutMapping
    public UtenteResponseDto updateProfile(@Valid @RequestBody ProfiloUpdateRequestDto request) {
        return users.updateCurrentProfile(request);
    }

    @GetMapping("/abbonamenti")
    @PreAuthorize("hasRole('CLIENTE')")
    public List<AbbonamentoResponseDto> getSubscriptions() {
        return profile.getAbbonamenti();
    }

    @GetMapping("/prenotazioni")
    @PreAuthorize("hasRole('CLIENTE')")
    public List<PrenotazioneLezioneResponseDto> getBookings() {
        return profile.getPrenotazioni();
    }

    @GetMapping("/schede")
    @PreAuthorize("hasRole('CLIENTE')")
    public List<SchedaAllenamentoResponseDto> getSheets() {
        return profile.getSchede();
    }

    @GetMapping("/esercizi-scheda")
    @PreAuthorize("hasRole('CLIENTE')")
    public List<AllenamentoEsercizioResponseDto> getPrescriptions() {
        return profile.getPrescrizioni();
    }

    @GetMapping("/esercizi")
    @PreAuthorize("hasRole('CLIENTE')")
    public List<EsercizioResponseDto> getExercises() {
        return profile.getEsercizi();
    }
}
