package it.sdf.calisteo.controller;

import it.sdf.calisteo.dto.CorsoRequestDto;
import it.sdf.calisteo.dto.CorsoResponseDto;
import it.sdf.calisteo.service.CorsoService;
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
@RequestMapping("/api/corsi")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Corsi", description = "Gestione della configurazione dei corsi ricorrenti")
public class CorsoController {

    private final CorsoService corsoService;

    public CorsoController(CorsoService corsoService) {
        this.corsoService = corsoService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ISTRUTTORE')")
    @Operation(summary = "Crea un corso", description = "Registra un corso e genera le lezioni previste dalla pianificazione.")
    @ApiResponses({ @ApiResponse(responseCode = "201", description = "Corso creato"),
            @ApiResponse(responseCode = "400", description = "Configurazione o ruolo istruttore non valido"),
            @ApiResponse(responseCode = "404", description = "Istruttore non trovato") })
    public ResponseEntity<CorsoResponseDto> create(@Valid @RequestBody CorsoRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(corsoService.create(request));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ISTRUTTORE')")
    @Operation(summary = "Recupera un corso")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Corso trovato"),
            @ApiResponse(responseCode = "404", description = "Corso non trovato") })
    public ResponseEntity<CorsoResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(corsoService.getById(id));
    }

    @GetMapping
    @PreAuthorize("hasRole('ISTRUTTORE')")
    @Operation(summary = "Elenca i corsi")
    @ApiResponse(responseCode = "200", description = "Elenco corsi restituito")
    public ResponseEntity<List<CorsoResponseDto>> getAll() {
        return ResponseEntity.ok(corsoService.getAll());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ISTRUTTORE')")
    @Operation(summary = "Aggiorna un corso", description = "Aggiorna esclusivamente un corso dell'istruttore autenticato. "
            + "Il titolare non può essere trasferito; le lezioni già assegnate a un sostituto restano invariate.")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Corso aggiornato"),
            @ApiResponse(responseCode = "400", description = "Configurazione del corso non valida"),
            @ApiResponse(responseCode = "404", description = "Corso o istruttore non trovato"),
            @ApiResponse(responseCode = "409", description = "Modifica concorrente di una lezione") })
    public ResponseEntity<CorsoResponseDto> update(@PathVariable Long id,
            @Valid @RequestBody CorsoRequestDto request) {
        return ResponseEntity.ok(corsoService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ISTRUTTORE')")
    @Operation(summary = "Elimina un corso")
    @ApiResponses({ @ApiResponse(responseCode = "204", description = "Corso eliminato"),
            @ApiResponse(responseCode = "404", description = "Corso non trovato"),
            @ApiResponse(responseCode = "409", description = "Corso collegato a lezioni esistenti") })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        corsoService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
