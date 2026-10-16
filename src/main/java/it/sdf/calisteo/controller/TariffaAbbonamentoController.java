package it.sdf.calisteo.controller;

import it.sdf.calisteo.dto.TariffaAbbonamentoRequestDto;
import it.sdf.calisteo.dto.TariffaAbbonamentoResponseDto;
import it.sdf.calisteo.dto.DeletionPreviewDto;
import it.sdf.calisteo.service.TariffaAbbonamentoService;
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
@RequestMapping("/api/tariffe-abbonamento")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Tariffe", description = "Gestione del listino delle tariffe di abbonamento")
public class TariffaAbbonamentoController {

    private final TariffaAbbonamentoService tariffaService;

    public TariffaAbbonamentoController(TariffaAbbonamentoService tariffaService) {
        this.tariffaService = tariffaService;
    }

    @PostMapping
    @PreAuthorize("hasRole('AMMINISTRATORE')")
    @Operation(summary = "Crea una tariffa")
    @ApiResponses({ @ApiResponse(responseCode = "201", description = "Tariffa creata"),
            @ApiResponse(responseCode = "400", description = "Dati tariffa non validi"),
            @ApiResponse(responseCode = "409", description = "Nome tariffa già esistente") })
    public ResponseEntity<TariffaAbbonamentoResponseDto> create(
            @Valid @RequestBody TariffaAbbonamentoRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tariffaService.create(request));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('AMMINISTRATORE')")
    @Operation(summary = "Recupera una tariffa")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Tariffa trovata"),
            @ApiResponse(responseCode = "404", description = "Tariffa non trovata") })
    public ResponseEntity<TariffaAbbonamentoResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(tariffaService.getById(id));
    }

    @GetMapping
    @PreAuthorize("hasRole('AMMINISTRATORE')")
    @Operation(summary = "Elenca le tariffe")
    @ApiResponse(responseCode = "200", description = "Elenco tariffe restituito")
    public ResponseEntity<List<TariffaAbbonamentoResponseDto>> getAll() {
        return ResponseEntity.ok(tariffaService.getAll());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('AMMINISTRATORE')")
    @Operation(summary = "Aggiorna una tariffa")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Tariffa aggiornata"),
            @ApiResponse(responseCode = "400", description = "Dati tariffa non validi"),
            @ApiResponse(responseCode = "404", description = "Tariffa non trovata"),
            @ApiResponse(responseCode = "409", description = "Nome tariffa già esistente") })
    public ResponseEntity<TariffaAbbonamentoResponseDto> update(@PathVariable Long id,
            @Valid @RequestBody TariffaAbbonamentoRequestDto request) {
        return ResponseEntity.ok(tariffaService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('AMMINISTRATORE')")
    @Operation(summary = "Elimina una tariffa e gli abbonamenti e pagamenti collegati")
    @ApiResponses({ @ApiResponse(responseCode = "204", description = "Tariffa eliminata"),
            @ApiResponse(responseCode = "404", description = "Tariffa non trovata") })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        tariffaService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/eliminazione-preview")
    @PreAuthorize("hasRole('AMMINISTRATORE')")
    public ResponseEntity<DeletionPreviewDto> previewDelete(@PathVariable Long id) {
        return ResponseEntity.ok(tariffaService.previewDelete(id));
    }
}
