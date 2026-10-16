package it.sdf.calisteo.controller;

import it.sdf.calisteo.dto.AssegnazioneOrfanoRequestDto;
import it.sdf.calisteo.dto.OrfaniResponseDto;
import it.sdf.calisteo.service.AssegnazioneOrfaniService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/da-assegnare")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAnyRole('AMMINISTRATORE','ISTRUTTORE')")
public class AssegnazioneOrfaniController {

    private final AssegnazioneOrfaniService assegnazioneService;

    public AssegnazioneOrfaniController(AssegnazioneOrfaniService assegnazioneService) {
        this.assegnazioneService = assegnazioneService;
    }

    @GetMapping
    public ResponseEntity<OrfaniResponseDto> getAll() {
        return ResponseEntity.ok(assegnazioneService.getAll());
    }

    @PostMapping("/corsi/{id}/presa-in-carico")
    public ResponseEntity<Void> takeCourse(@PathVariable Long id,
            @RequestBody(required = false) AssegnazioneOrfanoRequestDto request) {
        assegnazioneService.takeCourse(id, request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/lezioni/{id}/presa-in-carico")
    public ResponseEntity<Void> takeLesson(@PathVariable Long id,
            @RequestBody(required = false) AssegnazioneOrfanoRequestDto request) {
        assegnazioneService.takeLesson(id, request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/schede/{id}/presa-in-carico")
    public ResponseEntity<Void> takeSheet(@PathVariable Long id,
            @RequestBody(required = false) AssegnazioneOrfanoRequestDto request) {
        assegnazioneService.takeSheet(id, request);
        return ResponseEntity.noContent().build();
    }
}
