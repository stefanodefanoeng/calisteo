package it.sdf.calisteo.controller;

import it.sdf.calisteo.dto.request.LezioneRequestDto;
import it.sdf.calisteo.dto.response.LezioneResponseDto;
import it.sdf.calisteo.service.LezioneService;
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
@RequestMapping("/api/lezioni")
@Tag(name = "Lezioni", description = "Gestione delle singole lezioni pianificate")
public class LezioneController {

    private final LezioneService lezioneService;

    public LezioneController(LezioneService lezioneService) {
        this.lezioneService = lezioneService;
    }

    @PostMapping
    @Operation(summary = "Crea una lezione")
    @ApiResponses({ @ApiResponse(responseCode = "201", description = "Lezione creata"),
            @ApiResponse(responseCode = "400", description = "Dati della lezione non validi"),
            @ApiResponse(responseCode = "404", description = "Corso non trovato") })
    public ResponseEntity<LezioneResponseDto> create(@Valid @RequestBody LezioneRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(lezioneService.create(request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Recupera una lezione")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Lezione trovata"),
            @ApiResponse(responseCode = "404", description = "Lezione non trovata") })
    public ResponseEntity<LezioneResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(lezioneService.getById(id));
    }

    @GetMapping
    @Operation(summary = "Elenca le lezioni")
    @ApiResponse(responseCode = "200", description = "Elenco lezioni restituito")
    public ResponseEntity<List<LezioneResponseDto>> getAll() {
        return ResponseEntity.ok(lezioneService.getAll());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Aggiorna una lezione")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Lezione aggiornata"),
            @ApiResponse(responseCode = "400", description = "Dati o capienza non validi"),
            @ApiResponse(responseCode = "404", description = "Lezione o corso non trovati") })
    public ResponseEntity<LezioneResponseDto> update(@PathVariable Long id,
            @Valid @RequestBody LezioneRequestDto request) {
        return ResponseEntity.ok(lezioneService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Elimina una lezione")
    @ApiResponses({ @ApiResponse(responseCode = "204", description = "Lezione eliminata"),
            @ApiResponse(responseCode = "404", description = "Lezione non trovata"),
            @ApiResponse(responseCode = "409", description = "Lezione collegata a prenotazioni") })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        lezioneService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
