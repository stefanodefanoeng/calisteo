package it.sdf.calisteo.controller;

import it.sdf.calisteo.dto.AllenamentoEsercizioRequestDto;
import it.sdf.calisteo.dto.AllenamentoEsercizioResponseDto;
import it.sdf.calisteo.service.AllenamentoEsercizioService;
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
@RequestMapping("/api/allenamento-esercizi")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Esercizi scheda", description = "Gestione degli esercizi configurati nelle schede")
public class AllenamentoEsercizioController {

    private final AllenamentoEsercizioService allenamentoEsercizioService;

    public AllenamentoEsercizioController(AllenamentoEsercizioService allenamentoEsercizioService) {
        this.allenamentoEsercizioService = allenamentoEsercizioService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ISTRUTTORE')")
    @Operation(summary = "Aggiunge un esercizio a una scheda")
    @ApiResponses({ @ApiResponse(responseCode = "201", description = "Esercizio aggiunto alla scheda"),
            @ApiResponse(responseCode = "400", description = "Prescrizioni o riferimenti non validi"),
            @ApiResponse(responseCode = "404", description = "Scheda o esercizio non trovati") })
    public ResponseEntity<AllenamentoEsercizioResponseDto> create(
            @Valid @RequestBody AllenamentoEsercizioRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(allenamentoEsercizioService.create(request));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ISTRUTTORE')")
    @Operation(summary = "Recupera un esercizio configurato")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Esercizio configurato trovato"),
            @ApiResponse(responseCode = "404", description = "Esercizio configurato non trovato") })
    public ResponseEntity<AllenamentoEsercizioResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(allenamentoEsercizioService.getById(id));
    }

    @GetMapping
    @PreAuthorize("hasRole('ISTRUTTORE')")
    @Operation(summary = "Elenca gli esercizi configurati")
    @ApiResponse(responseCode = "200", description = "Elenco esercizi configurati restituito")
    public ResponseEntity<List<AllenamentoEsercizioResponseDto>> getAll() {
        return ResponseEntity.ok(allenamentoEsercizioService.getAll());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ISTRUTTORE')")
    @Operation(summary = "Aggiorna un esercizio configurato")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Esercizio configurato aggiornato"),
            @ApiResponse(responseCode = "400", description = "Prescrizioni o riferimenti non validi"),
            @ApiResponse(responseCode = "404", description = "Esercizio configurato non trovato") })
    public ResponseEntity<AllenamentoEsercizioResponseDto> update(@PathVariable Long id,
            @Valid @RequestBody AllenamentoEsercizioRequestDto request) {
        return ResponseEntity.ok(allenamentoEsercizioService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ISTRUTTORE')")
    @Operation(summary = "Rimuove un esercizio da una scheda")
    @ApiResponses({ @ApiResponse(responseCode = "204", description = "Esercizio rimosso"),
            @ApiResponse(responseCode = "404", description = "Esercizio configurato non trovato") })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        allenamentoEsercizioService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
