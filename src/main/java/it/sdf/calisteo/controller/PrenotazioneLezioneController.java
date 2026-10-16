package it.sdf.calisteo.controller;

import it.sdf.calisteo.dto.PrenotazioneLezioneCreateRequestDto;
import it.sdf.calisteo.dto.PrenotazioneLezioneResponseDto;
import it.sdf.calisteo.dto.DeletionPreviewDto;
import it.sdf.calisteo.service.PrenotazioneLezioneService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/prenotazioni-lezione")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Prenotazioni", description = "Gestione delle prenotazioni delle lezioni")
public class PrenotazioneLezioneController {

    private final PrenotazioneLezioneService prenotazioneService;

    public PrenotazioneLezioneController(PrenotazioneLezioneService prenotazioneService) {
        this.prenotazioneService = prenotazioneService;
    }

    @PostMapping
    @PreAuthorize("hasRole('CLIENTE')")
    @Operation(summary = "Prenota una lezione")
    @ApiResponses({ @ApiResponse(responseCode = "201", description = "Prenotazione creata"),
            @ApiResponse(responseCode = "400", description = "Richiesta non valida"),
            @ApiResponse(responseCode = "404", description = "Utente o lezione non trovati"),
            @ApiResponse(responseCode = "409", description = "Prenotazione duplicata, lezione annullata o capienza esaurita") })
    public ResponseEntity<PrenotazioneLezioneResponseDto> create(
            @Valid @RequestBody PrenotazioneLezioneCreateRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(prenotazioneService.createForCurrentUser(request));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('CLIENTE')")
    @Operation(summary = "Recupera una prenotazione")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Prenotazione trovata"),
            @ApiResponse(responseCode = "404", description = "Prenotazione non trovata") })
    public ResponseEntity<PrenotazioneLezioneResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(prenotazioneService.getById(id));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('CLIENTE','ISTRUTTORE','AMMINISTRATORE')")
    @Operation(summary = "Elenca le prenotazioni")
    @ApiResponse(responseCode = "200", description = "Elenco prenotazioni restituito")
    public ResponseEntity<List<PrenotazioneLezioneResponseDto>> getAll() {
        return ResponseEntity.ok(prenotazioneService.getAll());
    }

    @GetMapping("/{id}/eliminazione-preview")
    @PreAuthorize("hasAnyRole('ISTRUTTORE','AMMINISTRATORE')")
    public ResponseEntity<DeletionPreviewDto> previewDelete(@PathVariable Long id) {
        return ResponseEntity.ok(prenotazioneService.previewDelete(id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ISTRUTTORE','AMMINISTRATORE')")
    @Operation(summary = "Elimina fisicamente una prenotazione")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        prenotazioneService.deleteByStaff(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/cancella")
    @PreAuthorize("hasRole('CLIENTE')")
    @Operation(summary = "Cancella una propria prenotazione")
    public ResponseEntity<PrenotazioneLezioneResponseDto> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(prenotazioneService.cancelForCurrentUser(id));
    }
}
