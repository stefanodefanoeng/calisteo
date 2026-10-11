package it.sdf.calisteo.controller;

import it.sdf.calisteo.dto.request.PrenotazioneLezioneRequestDto;
import it.sdf.calisteo.dto.response.PrenotazioneLezioneResponseDto;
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

@RestController
@RequestMapping("/api/prenotazioni-lezione")
@Tag(name = "Prenotazioni", description = "Gestione delle prenotazioni delle lezioni")
public class PrenotazioneLezioneController {

    private final PrenotazioneLezioneService prenotazioneService;

    public PrenotazioneLezioneController(PrenotazioneLezioneService prenotazioneService) {
        this.prenotazioneService = prenotazioneService;
    }

    @PostMapping
    @Operation(summary = "Prenota una lezione")
    @ApiResponses({ @ApiResponse(responseCode = "201", description = "Prenotazione creata"),
            @ApiResponse(responseCode = "400", description = "Richiesta non valida"),
            @ApiResponse(responseCode = "404", description = "Utente o lezione non trovati"),
            @ApiResponse(responseCode = "409", description = "Prenotazione duplicata, lezione annullata o capienza esaurita") })
    public ResponseEntity<PrenotazioneLezioneResponseDto> create(
            @Valid @RequestBody PrenotazioneLezioneRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(prenotazioneService.create(request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Recupera una prenotazione")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Prenotazione trovata"),
            @ApiResponse(responseCode = "404", description = "Prenotazione non trovata") })
    public ResponseEntity<PrenotazioneLezioneResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(prenotazioneService.getById(id));
    }

    @GetMapping
    @Operation(summary = "Elenca le prenotazioni")
    @ApiResponse(responseCode = "200", description = "Elenco prenotazioni restituito")
    public ResponseEntity<List<PrenotazioneLezioneResponseDto>> getAll() {
        return ResponseEntity.ok(prenotazioneService.getAll());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Aggiorna una prenotazione")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Prenotazione aggiornata"),
            @ApiResponse(responseCode = "400", description = "Richiesta non valida"),
            @ApiResponse(responseCode = "404", description = "Prenotazione, utente o lezione non trovati"),
            @ApiResponse(responseCode = "409", description = "Prenotazione duplicata, lezione annullata o capienza esaurita") })
    public ResponseEntity<PrenotazioneLezioneResponseDto> update(@PathVariable Long id,
            @Valid @RequestBody PrenotazioneLezioneRequestDto request) {
        return ResponseEntity.ok(prenotazioneService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Elimina una prenotazione")
    @ApiResponses({ @ApiResponse(responseCode = "204", description = "Prenotazione eliminata"),
            @ApiResponse(responseCode = "404", description = "Prenotazione non trovata") })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        prenotazioneService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
