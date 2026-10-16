package it.sdf.calisteo.controller;

import it.sdf.calisteo.dto.SchedaAllenamentoRequestDto;
import it.sdf.calisteo.dto.SchedaAllenamentoResponseDto;
import it.sdf.calisteo.dto.DeletionPreviewDto;
import it.sdf.calisteo.service.SchedaAllenamentoService;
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
@RequestMapping("/api/schede-allenamento")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Schede allenamento", description = "Gestione delle bozze e delle schede assegnate ai clienti")
public class SchedaAllenamentoController {

    private final SchedaAllenamentoService schedaService;

    public SchedaAllenamentoController(SchedaAllenamentoService schedaService) {
        this.schedaService = schedaService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ISTRUTTORE')")
    @Operation(summary = "Crea una scheda di allenamento",
            description = "Richiede un autore ISTRUTTORE. Senza cliente la scheda deve essere non attiva.")
    @ApiResponses({ @ApiResponse(responseCode = "201", description = "Scheda creata"),
            @ApiResponse(responseCode = "400", description = "Dati scheda non validi"),
            @ApiResponse(responseCode = "404", description = "Cliente o istruttore non trovato"),
            @ApiResponse(responseCode = "409", description = "Il cliente ha già una scheda attiva") })
    public ResponseEntity<SchedaAllenamentoResponseDto> create(
            @Valid @RequestBody SchedaAllenamentoRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(schedaService.create(request));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('AMMINISTRATORE','ISTRUTTORE','CLIENTE')")
    @Operation(summary = "Recupera una scheda")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Scheda trovata"),
            @ApiResponse(responseCode = "404", description = "Scheda non trovata") })
    public ResponseEntity<SchedaAllenamentoResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(schedaService.getById(id));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('AMMINISTRATORE','ISTRUTTORE','CLIENTE')")
    @Operation(summary = "Elenca le schede")
    @ApiResponse(responseCode = "200", description = "Elenco schede restituito")
    public ResponseEntity<List<SchedaAllenamentoResponseDto>> getAll() {
        return ResponseEntity.ok(schedaService.getAll());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ISTRUTTORE')")
    @Operation(summary = "Aggiorna o assegna una scheda",
            description = "Consente l'assegnazione di una bozza a un CLIENTE. L'istruttore autore e' immutabile. "
                    + "Una sola scheda attiva per cliente.")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Scheda aggiornata"),
            @ApiResponse(responseCode = "400", description = "Dati scheda non validi"),
            @ApiResponse(responseCode = "404", description = "Scheda, cliente o istruttore non trovati"),
            @ApiResponse(responseCode = "409", description = "Il cliente ha già una scheda attiva") })
    public ResponseEntity<SchedaAllenamentoResponseDto> update(@PathVariable Long id,
            @Valid @RequestBody SchedaAllenamentoRequestDto request) {
        return ResponseEntity.ok(schedaService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ISTRUTTORE','AMMINISTRATORE')")
    @Operation(summary = "Elimina una scheda")
    @ApiResponses({ @ApiResponse(responseCode = "204", description = "Scheda eliminata"),
            @ApiResponse(responseCode = "404", description = "Scheda non trovata") })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        schedaService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/eliminazione-preview")
    @PreAuthorize("hasAnyRole('ISTRUTTORE','AMMINISTRATORE')")
    public ResponseEntity<DeletionPreviewDto> previewDelete(@PathVariable Long id) {
        return ResponseEntity.ok(schedaService.previewDelete(id));
    }
}
