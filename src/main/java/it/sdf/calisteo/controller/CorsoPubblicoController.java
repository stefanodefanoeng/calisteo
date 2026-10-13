package it.sdf.calisteo.controller;

import it.sdf.calisteo.dto.CorsoPubblicoResponseDto;
import it.sdf.calisteo.service.CorsoService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pubblico")
public class CorsoPubblicoController {

    private final CorsoService corsoService;

    public CorsoPubblicoController(CorsoService corsoService) {
        this.corsoService = corsoService;
    }

    @GetMapping("/corsi")
    public List<CorsoPubblicoResponseDto> getCorsiAttivi() {
        return corsoService.getPublicActiveCourses();
    }
}
