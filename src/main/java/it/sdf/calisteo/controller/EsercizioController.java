package it.sdf.calisteo.controller;

import it.sdf.calisteo.dto.EsercizioRequestDto;
import it.sdf.calisteo.dto.EsercizioResponseDto;
import it.sdf.calisteo.dto.DeletionPreviewDto;
import it.sdf.calisteo.service.EsercizioService;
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
@RequestMapping("/api/esercizi")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Esercizi", description = "Consultazione e gestione del catalogo degli esercizi")
public class EsercizioController {

    private final EsercizioService esercizioService;

    public EsercizioController(EsercizioService esercizioService) {
        this.esercizioService = esercizioService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ISTRUTTORE','AMMINISTRATORE')")
    @Operation(summary = "Crea un esercizio")
    @ApiResponses({ @ApiResponse(responseCode = "201", description = "Esercizio creato"),
            @ApiResponse(responseCode = "400", description = "Dati esercizio non validi"),
            @ApiResponse(responseCode = "409", description = "Nome esercizio già presente") })
    public ResponseEntity<EsercizioResponseDto> create(@Valid @RequestBody EsercizioRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(esercizioService.create(request));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ISTRUTTORE','AMMINISTRATORE')")
    @Operation(summary = "Recupera un esercizio")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Esercizio trovato"),
            @ApiResponse(responseCode = "404", description = "Esercizio non trovato") })
    public ResponseEntity<EsercizioResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(esercizioService.getById(id));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ISTRUTTORE','AMMINISTRATORE')")
    @Operation(summary = "Elenca gli esercizi")
    @ApiResponse(responseCode = "200", description = "Elenco esercizi restituito")
    public ResponseEntity<List<EsercizioResponseDto>> getAll() {
        return ResponseEntity.ok(esercizioService.getAll());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ISTRUTTORE','AMMINISTRATORE')")
    @Operation(summary = "Aggiorna un esercizio")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Esercizio aggiornato"),
            @ApiResponse(responseCode = "400", description = "Dati esercizio non validi"),
            @ApiResponse(responseCode = "404", description = "Esercizio non trovato"),
            @ApiResponse(responseCode = "409", description = "Nome esercizio già presente") })
    public ResponseEntity<EsercizioResponseDto> update(@PathVariable Long id,
            @Valid @RequestBody EsercizioRequestDto request) {
        return ResponseEntity.ok(esercizioService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ISTRUTTORE','AMMINISTRATORE')")
    @Operation(summary = "Elimina un esercizio")
    @ApiResponses({ @ApiResponse(responseCode = "204", description = "Esercizio eliminato"),
            @ApiResponse(responseCode = "404", description = "Esercizio non trovato"),
            @ApiResponse(responseCode = "409", description = "Esercizio utilizzato in una scheda") })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        esercizioService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/eliminazione-preview")
    @PreAuthorize("hasAnyRole('ISTRUTTORE','AMMINISTRATORE')")
    public ResponseEntity<DeletionPreviewDto> previewDelete(@PathVariable Long id) {
        return ResponseEntity.ok(esercizioService.previewDelete(id));
    }
}
