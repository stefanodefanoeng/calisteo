package it.sdf.calisteo.controller;

import it.sdf.calisteo.dto.UtenteRequestDto;
import it.sdf.calisteo.dto.UtenteResponseDto;
import it.sdf.calisteo.dto.ResetPasswordRequestDto;
import it.sdf.calisteo.dto.UtenteSelettoreDto;
import it.sdf.calisteo.dto.DeletionPreviewDto;
import it.sdf.calisteo.service.UtenteService;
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
@RequestMapping("/api/utenti")
@PreAuthorize("hasRole('AMMINISTRATORE')")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Utenti", description = "Gestione di clienti, istruttori e amministratori")
public class UtenteController {

    private final UtenteService utenteService;

    public UtenteController(UtenteService utenteService) {
        this.utenteService = utenteService;
    }

    @PostMapping
    @Operation(summary = "Crea un utente", description = "L'amministratore può creare solo CLIENTE o ISTRUTTORE.")
    @ApiResponses({ @ApiResponse(responseCode = "201", description = "Utente creato"),
            @ApiResponse(responseCode = "400", description = "Richiesta non valida"),
            @ApiResponse(responseCode = "409", description = "Email già utilizzata") })
    public ResponseEntity<UtenteResponseDto> create(@Valid @RequestBody UtenteRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(utenteService.create(request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Recupera un utente", description = "Restituisce l'utente identificato dall'ID.")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Utente trovato"),
            @ApiResponse(responseCode = "404", description = "Utente non trovato") })
    public ResponseEntity<UtenteResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(utenteService.getById(id));
    }

    @GetMapping
    @Operation(summary = "Elenca gli utenti")
    @ApiResponse(responseCode = "200", description = "Elenco utenti restituito")
    public ResponseEntity<List<UtenteResponseDto>> getAll() {
        return ResponseEntity.ok(utenteService.getAll());
    }

    @GetMapping("/selettore-clienti")
    @PreAuthorize("hasRole('ISTRUTTORE')")
    public ResponseEntity<List<UtenteSelettoreDto>> getClientSelector() {
        return ResponseEntity.ok(utenteService.getClientSelector());
    }

    @GetMapping("/selettore-istruttori")
    public ResponseEntity<List<UtenteSelettoreDto>> getInstructorSelector() {
        return ResponseEntity.ok(utenteService.getInstructorSelector());
    }

    @PostMapping("/{id}/reset-password")
    public ResponseEntity<Void> resetPassword(@PathVariable Long id,
            @Valid @RequestBody ResetPasswordRequestDto request) {
        utenteService.resetPassword(id, request.nuovaPassword());
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    @Operation(summary = "Aggiorna un utente",
            description = "Non consente cambi ruolo quando esistono associazioni come cliente o istruttore.")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Utente aggiornato"),
            @ApiResponse(responseCode = "400", description = "Richiesta non valida"),
            @ApiResponse(responseCode = "404", description = "Utente non trovato"),
            @ApiResponse(responseCode = "409", description = "Email già utilizzata") })
    public ResponseEntity<UtenteResponseDto> update(@PathVariable Long id,
            @Valid @RequestBody UtenteRequestDto request) {
        return ResponseEntity.ok(utenteService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Elimina un utente")
    @ApiResponses({ @ApiResponse(responseCode = "204", description = "Utente eliminato"),
            @ApiResponse(responseCode = "404", description = "Utente non trovato"),
            @ApiResponse(responseCode = "409", description = "Operazione non consentita dai vincoli referenziali") })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        utenteService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/eliminazione-preview")
    public ResponseEntity<DeletionPreviewDto> previewDelete(@PathVariable Long id) {
        return ResponseEntity.ok(utenteService.previewDelete(id));
    }
}
