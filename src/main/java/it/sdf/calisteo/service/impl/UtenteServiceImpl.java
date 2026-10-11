package it.sdf.calisteo.service.impl;

import it.sdf.calisteo.dto.request.UtenteRequestDto;
import it.sdf.calisteo.dto.response.UtenteResponseDto;
import it.sdf.calisteo.entity.Utente;
import it.sdf.calisteo.entity.enums.Ruolo;
import it.sdf.calisteo.mapper.UtenteMapper;
import it.sdf.calisteo.repository.AbbonamentoRepository;
import it.sdf.calisteo.repository.PrenotazioneLezioneRepository;
import it.sdf.calisteo.repository.UtenteRepository;
import it.sdf.calisteo.service.UtenteService;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UtenteServiceImpl implements UtenteService {

    private final UtenteRepository utenteRepository;
    private final AbbonamentoRepository abbonamentoRepository;
    private final PrenotazioneLezioneRepository prenotazioneRepository;

    public UtenteServiceImpl(UtenteRepository utenteRepository, AbbonamentoRepository abbonamentoRepository,
            PrenotazioneLezioneRepository prenotazioneRepository) {
        this.utenteRepository = utenteRepository;
        this.abbonamentoRepository = abbonamentoRepository;
        this.prenotazioneRepository = prenotazioneRepository;
    }

    @Override
    @Transactional
    public UtenteResponseDto create(UtenteRequestDto request) {
        validateEmail(request, null);
        return UtenteMapper.toResponseDto(utenteRepository.save(UtenteMapper.toEntity(request)));
    }

    @Override
    @Transactional
    public UtenteResponseDto update(Long id, UtenteRequestDto request) {
        Utente entity = requireUtente(id);
        validateEmail(request, id);
        Utente updated = UtenteMapper.toEntity(request);
        if (updated.getRuolo() == Ruolo.AMMINISTRATORE
                && (!abbonamentoRepository.findByUtenteId(id).isEmpty()
                        || !prenotazioneRepository.findByUtenteId(id).isEmpty())) {
            throw new IllegalStateException(
                    "Un utente con abbonamenti o prenotazioni non può diventare amministratore");
        }
        entity.setNome(updated.getNome());
        entity.setCognome(updated.getCognome());
        entity.setEmail(updated.getEmail());
        entity.setPassword(updated.getPassword());
        entity.setRuolo(updated.getRuolo());
        entity.setStato(updated.getStato());
        entity.setDataRegistrazione(updated.getDataRegistrazione());
        return UtenteMapper.toResponseDto(utenteRepository.save(entity));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        utenteRepository.delete(requireUtente(id));
    }

    @Override
    @Transactional(readOnly = true)
    public UtenteResponseDto getById(Long id) {
        return UtenteMapper.toResponseDto(requireUtente(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UtenteResponseDto> getAll() {
        return utenteRepository.findAll().stream().map(UtenteMapper::toResponseDto).toList();
    }

    private Utente requireUtente(Long id) {
        return utenteRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Utente non trovato: " + id));
    }

    private void validateEmail(UtenteRequestDto request, Long excludedId) {
        if (request == null || request.getEmail() == null || request.getEmail().isBlank()) {
            throw new IllegalArgumentException("L'email è obbligatoria");
        }
        utenteRepository.findByEmail(request.getEmail()).ifPresent(existing -> {
            if (!existing.getId().equals(excludedId)) {
                throw new IllegalArgumentException("Email già registrata: " + request.getEmail());
            }
        });
    }
}
