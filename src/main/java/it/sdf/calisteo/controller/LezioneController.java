package it.sdf.calisteo.controller;

import it.sdf.calisteo.dto.LezioneRequestDto;
import it.sdf.calisteo.dto.LezioneResponseDto;
import it.sdf.calisteo.service.LezioneService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.time.LocalDate;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/lezioni")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Lezioni", description = "Gestione delle singole lezioni pianificate")
public class LezioneController {

    private final LezioneService lezioneService;

    public LezioneController(LezioneService lezioneService) {
        this.lezioneService = lezioneService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ISTRUTTORE')")
    @Operation(summary = "Crea una lezione", description = "Eredita l'istruttore del corso.")
    @ApiResponses({ @ApiResponse(responseCode = "201", description = "Lezione creata"),
            @ApiResponse(responseCode = "400", description = "Dati della lezione non validi"),
            @ApiResponse(responseCode = "404", description = "Corso non trovato") })
    public ResponseEntity<LezioneResponseDto> create(@Valid @RequestBody LezioneRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(lezioneService.create(request));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ISTRUTTORE','CLIENTE')")
    @Operation(summary = "Recupera una lezione")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Lezione trovata"),
            @ApiResponse(responseCode = "404", description = "Lezione non trovata") })
    public ResponseEntity<LezioneResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(lezioneService.getById(id));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ISTRUTTORE','CLIENTE')")
    @Operation(summary = "Elenca le lezioni")
    @ApiResponse(responseCode = "200", description = "Elenco lezioni restituito")
    public ResponseEntity<List<LezioneResponseDto>> getAll(
            @RequestParam(required = false) Long corsoId,
            @RequestParam(required = false) LocalDate dal,
            @RequestParam(required = false) LocalDate al) {
        return ResponseEntity.ok(lezioneService.getAll(corsoId, dal, al));
    }

    @GetMapping("/disponibili")
    @PreAuthorize("hasRole('ISTRUTTORE')")
    @Operation(summary = "Elenca le lezioni disponibili",
            description = "Lezioni senza istruttore, non annullate e non ancora iniziate.")
    public ResponseEntity<List<LezioneResponseDto>> getDisponibili() {
        return ResponseEntity.ok(lezioneService.getDisponibili());
    }

    @PostMapping("/{id}/rinuncia")
    @PreAuthorize("hasRole('ISTRUTTORE')")
    @Operation(summary = "Rinuncia a una propria lezione",
            description = "Rimuove l'istruttore senza annullare la lezione o cambiare le prenotazioni. "
                    + "Consentita solo prima dell'inizio; l'istruttore è ricavato dalla sessione autenticata.")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Lezione resa disponibile"),
            @ApiResponse(responseCode = "400", description = "ID o ruolo istruttore non valido"),
            @ApiResponse(responseCode = "404", description = "Lezione o istruttore non trovato"),
            @ApiResponse(responseCode = "409", description = "Istruttore non titolare, lezione annullata o iniziata") })
    public ResponseEntity<LezioneResponseDto> rinuncia(@PathVariable Long id,
            @org.springframework.web.bind.annotation.RequestBody(required = false) java.util.Map<String, Object> request) {
        return ResponseEntity.ok(lezioneService.rinuncia(id));
    }

    @PostMapping("/{id}/presa-in-carico")
    @PreAuthorize("hasRole('ISTRUTTORE')")
    @Operation(summary = "Prende in carico una lezione disponibile",
            description = "Assegna un istruttore a una lezione non annullata e non ancora iniziata. "
                    + "Conserva le prenotazioni; l'istruttore è ricavato dalla sessione autenticata.")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Lezione assegnata"),
            @ApiResponse(responseCode = "400", description = "ID o ruolo istruttore non valido"),
            @ApiResponse(responseCode = "404", description = "Lezione o istruttore non trovato"),
            @ApiResponse(responseCode = "409", description = "Lezione assegnata, annullata o iniziata") })
    public ResponseEntity<LezioneResponseDto> prendiInCarico(@PathVariable Long id,
            @org.springframework.web.bind.annotation.RequestBody(required = false) java.util.Map<String, Object> request) {
        return ResponseEntity.ok(lezioneService.prendiInCarico(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ISTRUTTORE')")
    @Operation(summary = "Aggiorna una lezione",
            description = "Non modifica l'istruttore assegnato; usare rinuncia e presa in carico.")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Lezione aggiornata"),
            @ApiResponse(responseCode = "400", description = "Dati o capienza non validi"),
            @ApiResponse(responseCode = "404", description = "Lezione o corso non trovati") })
    public ResponseEntity<LezioneResponseDto> update(@PathVariable Long id,
            @Valid @RequestBody LezioneRequestDto request) {
        return ResponseEntity.ok(lezioneService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ISTRUTTORE')")
    @Operation(summary = "Elimina una lezione")
    @ApiResponses({ @ApiResponse(responseCode = "204", description = "Lezione eliminata"),
            @ApiResponse(responseCode = "404", description = "Lezione non trovata"),
            @ApiResponse(responseCode = "409", description = "Lezione collegata a prenotazioni") })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        lezioneService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
