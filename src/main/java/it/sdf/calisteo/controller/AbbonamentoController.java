package it.sdf.calisteo.controller;

import it.sdf.calisteo.dto.AbbonamentoRequestDto;
import it.sdf.calisteo.dto.AbbonamentoResponseDto;
import it.sdf.calisteo.dto.DeletionPreviewDto;
import it.sdf.calisteo.service.AbbonamentoService;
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
@RequestMapping("/api/abbonamenti")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Abbonamenti", description = "Gestione degli abbonamenti e del relativo stato")
public class AbbonamentoController {

    private final AbbonamentoService abbonamentoService;

    public AbbonamentoController(AbbonamentoService abbonamentoService) {
        this.abbonamentoService = abbonamentoService;
    }

    @PostMapping
    @PreAuthorize("hasRole('AMMINISTRATORE')")
    @Operation(summary = "Crea un abbonamento")
    @ApiResponses({ @ApiResponse(responseCode = "201", description = "Abbonamento creato"),
            @ApiResponse(responseCode = "400", description = "Richiesta non valida"),
            @ApiResponse(responseCode = "404", description = "Utente o tariffa non trovati"),
            @ApiResponse(responseCode = "409", description = "Cliente già titolare di un abbonamento attivo o sospeso") })
    public ResponseEntity<AbbonamentoResponseDto> create(@Valid @RequestBody AbbonamentoRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(abbonamentoService.create(request));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('AMMINISTRATORE')")
    @Operation(summary = "Recupera un abbonamento")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Abbonamento trovato"),
            @ApiResponse(responseCode = "404", description = "Abbonamento non trovato") })
    public ResponseEntity<AbbonamentoResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(abbonamentoService.getById(id));
    }

    @GetMapping
    @PreAuthorize("hasRole('AMMINISTRATORE')")
    @Operation(summary = "Elenca gli abbonamenti")
    @ApiResponse(responseCode = "200", description = "Elenco abbonamenti restituito")
    public ResponseEntity<List<AbbonamentoResponseDto>> getAll() {
        return ResponseEntity.ok(abbonamentoService.getAll());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('AMMINISTRATORE')")
    @Operation(summary = "Aggiorna un abbonamento")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Abbonamento aggiornato"),
            @ApiResponse(responseCode = "400", description = "Richiesta non valida"),
            @ApiResponse(responseCode = "404", description = "Abbonamento, utente o tariffa non trovati"),
            @ApiResponse(responseCode = "409", description = "Conflitto con lo stato o lo storico dei pagamenti") })
    public ResponseEntity<AbbonamentoResponseDto> update(@PathVariable Long id,
            @Valid @RequestBody AbbonamentoRequestDto request) {
        return ResponseEntity.ok(abbonamentoService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('AMMINISTRATORE')")
    @Operation(summary = "Elimina un abbonamento e i relativi pagamenti")
    @ApiResponses({ @ApiResponse(responseCode = "204", description = "Abbonamento eliminato"),
            @ApiResponse(responseCode = "404", description = "Abbonamento non trovato") })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        abbonamentoService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/eliminazione-preview")
    @PreAuthorize("hasRole('AMMINISTRATORE')")
    public ResponseEntity<DeletionPreviewDto> previewDelete(@PathVariable Long id) {
        return ResponseEntity.ok(abbonamentoService.previewDelete(id));
    }
}
