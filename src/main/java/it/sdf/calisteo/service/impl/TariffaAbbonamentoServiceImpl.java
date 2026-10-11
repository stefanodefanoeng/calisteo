package it.sdf.calisteo.service.impl;

import it.sdf.calisteo.dto.request.TariffaAbbonamentoRequestDto;
import it.sdf.calisteo.dto.response.TariffaAbbonamentoResponseDto;
import it.sdf.calisteo.entity.TariffaAbbonamento;
import it.sdf.calisteo.mapper.TariffaAbbonamentoMapper;
import it.sdf.calisteo.repository.TariffaAbbonamentoRepository;
import it.sdf.calisteo.service.TariffaAbbonamentoService;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TariffaAbbonamentoServiceImpl implements TariffaAbbonamentoService {

    private final TariffaAbbonamentoRepository tariffaRepository;

    public TariffaAbbonamentoServiceImpl(TariffaAbbonamentoRepository tariffaRepository) {
        this.tariffaRepository = tariffaRepository;
    }

    @Override
    @Transactional
    public TariffaAbbonamentoResponseDto create(TariffaAbbonamentoRequestDto request) {
        validateRequest(request);
        ensureUniqueName(request.getNome(), null);
        return TariffaAbbonamentoMapper.toResponseDto(
                tariffaRepository.save(TariffaAbbonamentoMapper.toEntity(request)));
    }

    @Override
    @Transactional
    public TariffaAbbonamentoResponseDto update(Long id, TariffaAbbonamentoRequestDto request) {
        TariffaAbbonamento entity = requireTariffa(id);
        validateRequest(request);
        ensureUniqueName(request.getNome(), id);
        TariffaAbbonamento updated = TariffaAbbonamentoMapper.toEntity(request);
        entity.setNome(updated.getNome());
        entity.setPrezzo(updated.getPrezzo());
        entity.setDurataMesi(updated.getDurataMesi());
        entity.setAttiva(updated.getAttiva());
        entity.setDescrizione(updated.getDescrizione());
        return TariffaAbbonamentoMapper.toResponseDto(tariffaRepository.save(entity));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        TariffaAbbonamento tariffa = requireTariffa(id);
        tariffa.setAttiva(false);
        tariffaRepository.save(tariffa);
    }

    @Override
    @Transactional(readOnly = true)
    public TariffaAbbonamentoResponseDto getById(Long id) {
        return TariffaAbbonamentoMapper.toResponseDto(requireTariffa(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TariffaAbbonamentoResponseDto> getAll() {
        return tariffaRepository.findAll().stream().map(TariffaAbbonamentoMapper::toResponseDto).toList();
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
}
