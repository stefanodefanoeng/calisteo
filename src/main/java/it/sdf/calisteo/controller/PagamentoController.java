package it.sdf.calisteo.controller;

import it.sdf.calisteo.dto.PagamentoRequestDto;
import it.sdf.calisteo.dto.PagamentoResponseDto;
import it.sdf.calisteo.service.PagamentoService;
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
@RequestMapping("/api/pagamenti")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Pagamenti", description = "Registrazione e consultazione dei pagamenti")
public class PagamentoController {

    private final PagamentoService pagamentoService;

    public PagamentoController(PagamentoService pagamentoService) {
        this.pagamentoService = pagamentoService;
    }

    @PostMapping
    @PreAuthorize("hasRole('AMMINISTRATORE')")
    @Operation(summary = "Registra un pagamento", description = "Registra un versamento e aggiorna gli importi dell'abbonamento.")
    @ApiResponses({ @ApiResponse(responseCode = "201", description = "Pagamento registrato"),
            @ApiResponse(responseCode = "400", description = "Importo o richiesta non validi"),
            @ApiResponse(responseCode = "404", description = "Abbonamento o tariffa non trovati"),
            @ApiResponse(responseCode = "409", description = "Pagamento non coerente con l'abbonamento") })
    public ResponseEntity<PagamentoResponseDto> create(@Valid @RequestBody PagamentoRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pagamentoService.create(request));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('AMMINISTRATORE')")
    @Operation(summary = "Recupera un pagamento")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Pagamento trovato"),
            @ApiResponse(responseCode = "404", description = "Pagamento non trovato") })
    public ResponseEntity<PagamentoResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(pagamentoService.getById(id));
    }

    @GetMapping
    @PreAuthorize("hasRole('AMMINISTRATORE')")
    @Operation(summary = "Elenca i pagamenti")
    @ApiResponse(responseCode = "200", description = "Elenco pagamenti restituito")
    public ResponseEntity<List<PagamentoResponseDto>> getAll() {
        return ResponseEntity.ok(pagamentoService.getAll());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('AMMINISTRATORE')")
    @Operation(summary = "Aggiorna un pagamento")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Pagamento aggiornato"),
            @ApiResponse(responseCode = "400", description = "Richiesta non valida"),
            @ApiResponse(responseCode = "404", description = "Pagamento, abbonamento o tariffa non trovati"),
            @ApiResponse(responseCode = "409", description = "Pagamento non coerente con l'abbonamento") })
    public ResponseEntity<PagamentoResponseDto> update(@PathVariable Long id,
            @Valid @RequestBody PagamentoRequestDto request) {
        return ResponseEntity.ok(pagamentoService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('AMMINISTRATORE')")
    @Operation(summary = "Elimina un pagamento", description = "Rimuove il versamento e ricalcola gli importi dell'abbonamento.")
    @ApiResponses({ @ApiResponse(responseCode = "204", description = "Pagamento eliminato"),
            @ApiResponse(responseCode = "404", description = "Pagamento non trovato") })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        pagamentoService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
