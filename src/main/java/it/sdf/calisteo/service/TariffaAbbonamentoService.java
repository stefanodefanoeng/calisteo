package it.sdf.calisteo.service;

import it.sdf.calisteo.dto.TariffaAbbonamentoRequestDto;
import it.sdf.calisteo.dto.TariffaAbbonamentoResponseDto;
import it.sdf.calisteo.dto.DeletionPreviewDto;
import it.sdf.calisteo.entity.TariffaAbbonamento;
import it.sdf.calisteo.repository.TariffaAbbonamentoRepository;
import it.sdf.calisteo.repository.AbbonamentoRepository;
import it.sdf.calisteo.repository.PagamentoRepository;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TariffaAbbonamentoService {

    private final TariffaAbbonamentoRepository tariffaRepository;
    private final AbbonamentoRepository abbonamentoRepository;
    private final PagamentoRepository pagamentoRepository;

    public TariffaAbbonamentoService(TariffaAbbonamentoRepository tariffaRepository,
            AbbonamentoRepository abbonamentoRepository, PagamentoRepository pagamentoRepository) {
        this.tariffaRepository = tariffaRepository;
        this.abbonamentoRepository = abbonamentoRepository;
        this.pagamentoRepository = pagamentoRepository;
    }

    @Transactional
    public TariffaAbbonamentoResponseDto create(TariffaAbbonamentoRequestDto request) {
        validateRequest(request);
        ensureUniqueName(request.getNome(), null);
        return toResponseDto(tariffaRepository.save(toEntity(request)));
    }

    @Transactional
    public TariffaAbbonamentoResponseDto update(Long id, TariffaAbbonamentoRequestDto request) {
        TariffaAbbonamento entity = requireTariffa(id);
        validateRequest(request);
        ensureUniqueName(request.getNome(), id);
        TariffaAbbonamento updated = toEntity(request);
        entity.setNome(updated.getNome());
        entity.setPrezzo(updated.getPrezzo());
        entity.setDurataMesi(updated.getDurataMesi());
        entity.setAttiva(updated.getAttiva());
        entity.setDescrizione(updated.getDescrizione());
        return toResponseDto(tariffaRepository.save(entity));
    }

    @Transactional
    public void delete(Long id) {
        TariffaAbbonamento tariffa = requireTariffa(id);
        pagamentoRepository.deleteByTariffaId(id);
        pagamentoRepository.deleteByAbbonamentoTariffaId(id);
        abbonamentoRepository.deleteByTariffaId(id);
        tariffaRepository.delete(tariffa);
    }

    @Transactional(readOnly = true)
    public DeletionPreviewDto previewDelete(Long id) {
        TariffaAbbonamento tariffa = requireTariffa(id);
        long subscriptions = abbonamentoRepository.findByTariffaAbbonamentoId(id).size();
        long payments = pagamentoRepository.countImpactedByTariffa(id);
        return new DeletionPreviewDto("Eliminare definitivamente la tariffa \"" + tariffa.getNome() + "\"?",
                List.of("Abbonamenti eliminati: " + subscriptions,
                        "Pagamenti eliminati: " + payments),
                true, null);
    }

    @Transactional(readOnly = true)
    public TariffaAbbonamentoResponseDto getById(Long id) {
        return toResponseDto(requireTariffa(id));
    }

    @Transactional(readOnly = true)
    public List<TariffaAbbonamentoResponseDto> getAll() {
        return tariffaRepository.findAll().stream().map(this::toResponseDto).toList();
    }

    private TariffaAbbonamento requireTariffa(Long id) {
        return tariffaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Tariffa abbonamento non trovata: " + id));
    }

    private void validateRequest(TariffaAbbonamentoRequestDto request) {
        if (request == null || request.getNome() == null || request.getNome().isBlank()
                || request.getPrezzo() == null || request.getDurataMesi() == null) {
            throw new IllegalArgumentException("Nome, prezzo e durata della tariffa sono obbligatori");
        }
        if (request.getPrezzo().compareTo(BigDecimal.ZERO) < 0 || request.getDurataMesi() <= 0) {
            throw new IllegalArgumentException("Prezzo non negativo e durata positiva richiesti");
        }
    }

    private void ensureUniqueName(String nome, Long excludedId) {
        boolean duplicate = tariffaRepository.findAll().stream()
                .anyMatch(tariffa -> tariffa.getNome().equalsIgnoreCase(nome.trim())
                        && !tariffa.getId().equals(excludedId));
        if (duplicate) {
            throw new IllegalArgumentException("Esiste già una tariffa con nome: " + nome);
        }
    }

    private TariffaAbbonamento toEntity(TariffaAbbonamentoRequestDto request) {
        return new TariffaAbbonamento(request.getNome(), request.getPrezzo(), request.getDurataMesi(),
                request.getAttiva(), request.getDescrizione());
    }

    private TariffaAbbonamentoResponseDto toResponseDto(TariffaAbbonamento tariffa) {
        return new TariffaAbbonamentoResponseDto(tariffa.getId(), tariffa.getNome(), tariffa.getPrezzo(),
                tariffa.getDurataMesi(), tariffa.getAttiva(), tariffa.getDescrizione(),
                tariffa.getCreatedAt(), tariffa.getCreatedBy(), tariffa.getUpdatedAt(), tariffa.getUpdatedBy());
    }
}
