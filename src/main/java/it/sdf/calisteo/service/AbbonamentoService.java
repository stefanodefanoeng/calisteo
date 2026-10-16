package it.sdf.calisteo.service;

import it.sdf.calisteo.dto.AbbonamentoRequestDto;
import it.sdf.calisteo.dto.AbbonamentoResponseDto;
import it.sdf.calisteo.dto.DeletionPreviewDto;
import it.sdf.calisteo.entity.Abbonamento;
import it.sdf.calisteo.entity.Pagamento;
import it.sdf.calisteo.entity.TariffaAbbonamento;
import it.sdf.calisteo.entity.Utente;
import it.sdf.calisteo.entity.enums.Ruolo;
import it.sdf.calisteo.entity.enums.StatoAbbonamento;
import it.sdf.calisteo.repository.AbbonamentoRepository;
import it.sdf.calisteo.repository.PagamentoRepository;
import it.sdf.calisteo.repository.TariffaAbbonamentoRepository;
import it.sdf.calisteo.repository.UtenteRepository;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AbbonamentoService {

    private final AbbonamentoRepository abbonamentoRepository;
    private final UtenteRepository utenteRepository;
    private final TariffaAbbonamentoRepository tariffaRepository;
    private final PagamentoRepository pagamentoRepository;

    public AbbonamentoService(AbbonamentoRepository abbonamentoRepository,
            UtenteRepository utenteRepository, TariffaAbbonamentoRepository tariffaRepository,
            PagamentoRepository pagamentoRepository) {
        this.abbonamentoRepository = abbonamentoRepository;
        this.utenteRepository = utenteRepository;
        this.tariffaRepository = tariffaRepository;
        this.pagamentoRepository = pagamentoRepository;
    }

    @Transactional
    public AbbonamentoResponseDto create(AbbonamentoRequestDto request) {
        validateRequest(request);
        Utente utente = requireCliente(request.getUtenteId());
        TariffaAbbonamento tariffa = requireTariffa(request.getTariffaAbbonamentoId());
        if (!Boolean.TRUE.equals(tariffa.getAttiva())) {
            throw new IllegalArgumentException("Non è possibile acquistare una tariffa disattivata");
        }
        validateExclusiveStatus(utente.getId(), request.getStato(), null);

        Abbonamento entity = toEntity(request);
        entity.setUtente(utente);
        entity.setTariffaAbbonamento(tariffa);
        entity.setImportoTotalePagato(BigDecimal.ZERO);
        entity.setImportoResiduo(tariffa.getPrezzo());
        return toResponseDto(abbonamentoRepository.save(entity));
    }

    @Transactional
    public AbbonamentoResponseDto update(Long id, AbbonamentoRequestDto request) {
        Abbonamento entity = requireAbbonamento(id);
        validateRequest(request);
        Abbonamento updated = toEntity(request);
        Utente utente = requireCliente(request.getUtenteId());
        TariffaAbbonamento tariffa = requireTariffa(request.getTariffaAbbonamentoId());
        List<Pagamento> pagamenti = paymentsFor(id);
        Long existingTariffId = entity.getTariffaAbbonamento().getId();
        if (!pagamenti.isEmpty() && !tariffa.getId().equals(entity.getTariffaAbbonamento().getId())) {
            throw new IllegalArgumentException("La tariffa non può essere cambiata dopo la registrazione di pagamenti");
        }
        if (pagamenti.isEmpty() && !tariffa.getId().equals(existingTariffId)
                && !Boolean.TRUE.equals(tariffa.getAttiva())) {
            throw new IllegalArgumentException("Non è possibile assegnare una tariffa disattivata");
        }
        validateExclusiveStatus(utente.getId(), updated.getStato(), id);
        BigDecimal price = pagamenti.isEmpty()
                ? (tariffa.getId().equals(existingTariffId)
                        ? originalPrice(entity, pagamenti)
                        : tariffa.getPrezzo())
                : pagamenti.getFirst().getPrezzoTariffa();
        entity.setDataInizio(updated.getDataInizio());
        entity.setDataFine(updated.getDataFine());
        entity.setStato(updated.getStato());
        entity.setUtente(utente);
        entity.setTariffaAbbonamento(tariffa);
        updateAmounts(entity, pagamenti, price);
        return toResponseDto(abbonamentoRepository.save(entity));
    }

    @Transactional
    public void delete(Long id) {
        Abbonamento entity = requireAbbonamento(id);
        pagamentoRepository.deleteByAbbonamentoId(id);
        abbonamentoRepository.delete(entity);
    }

    @Transactional(readOnly = true)
    public DeletionPreviewDto previewDelete(Long id) {
        Abbonamento entity = requireAbbonamento(id);
        return new DeletionPreviewDto("Eliminare definitivamente l'abbonamento #" + id + "?",
                List.of("Pagamenti eliminati: " + paymentsFor(id).size()), true, null);
    }

    @Transactional(readOnly = true)
    public AbbonamentoResponseDto getById(Long id) {
        return toResponseDto(requireAbbonamento(id));
    }

    @Transactional(readOnly = true)
    public List<AbbonamentoResponseDto> getAll() {
        return abbonamentoRepository.findAll().stream().map(this::toResponseDto).toList();
    }

    private Abbonamento requireAbbonamento(Long id) {
        return abbonamentoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Abbonamento non trovato: " + id));
    }

    private void validateRequest(AbbonamentoRequestDto request) {
        if (request == null || request.getDataInizio() == null || request.getDataFine() == null
                || request.getStato() == null || request.getUtenteId() == null
                || request.getTariffaAbbonamentoId() == null) {
            throw new IllegalArgumentException("Dati obbligatori dell'abbonamento mancanti");
        }
        if (request.getDataFine().isBefore(request.getDataInizio())) {
            throw new IllegalArgumentException("La data fine non può precedere la data inizio");
        }
    }

    private Utente requireCliente(Long id) {
        Utente utente = utenteRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Utente non trovato: " + id));
        if (utente.getRuolo() != Ruolo.CLIENTE) {
            throw new IllegalArgumentException("Solo un cliente può possedere abbonamenti");
        }
        return utente;
    }

    private TariffaAbbonamento requireTariffa(Long id) {
        return tariffaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Tariffa non trovata: " + id));
    }

    private void validateExclusiveStatus(Long utenteId, StatoAbbonamento stato, Long excludedId) {
        if (stato != StatoAbbonamento.ATTIVO && stato != StatoAbbonamento.SOSPESO) {
            return;
        }
        boolean occupied = abbonamentoRepository.findByUtenteId(utenteId).stream()
                .anyMatch(existing -> !existing.getId().equals(excludedId)
                        && (existing.getStato() == StatoAbbonamento.ATTIVO
                                || existing.getStato() == StatoAbbonamento.SOSPESO));
        if (occupied) {
            throw new IllegalStateException("Il cliente possiede già un abbonamento attivo o sospeso");
        }
    }

    private List<Pagamento> paymentsFor(Long abbonamentoId) {
        return pagamentoRepository.findAll().stream()
                .filter(pagamento -> pagamento.getAbbonamento() != null
                        && abbonamentoId.equals(pagamento.getAbbonamento().getId()))
                .toList();
    }

    private BigDecimal originalPrice(Abbonamento entity, List<Pagamento> pagamenti) {
        if (!pagamenti.isEmpty()) {
            return pagamenti.getFirst().getPrezzoTariffa();
        }
        return zeroIfNull(entity.getImportoTotalePagato()).add(zeroIfNull(entity.getImportoResiduo()));
    }

    private void updateAmounts(Abbonamento entity, List<Pagamento> pagamenti, BigDecimal priceFallback) {
        BigDecimal price = pagamenti.isEmpty() ? priceFallback : pagamenti.getFirst().getPrezzoTariffa();
        BigDecimal totalPaid = pagamenti.stream().map(Pagamento::getImporto)
                .map(this::zeroIfNull).reduce(BigDecimal.ZERO, BigDecimal::add);
        entity.setImportoTotalePagato(totalPaid);
        entity.setImportoResiduo(zeroIfNull(price).subtract(totalPaid));
    }

    private BigDecimal zeroIfNull(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private Abbonamento toEntity(AbbonamentoRequestDto request) {
        Abbonamento abbonamento = new Abbonamento(request.getDataInizio(), request.getDataFine(), request.getStato(),
                request.getImportoTotalePagato(), request.getImportoResiduo(), null, null);
        if (request.getUtenteId() != null) {
            Utente utente = new Utente();
            utente.setId(request.getUtenteId());
            abbonamento.setUtente(utente);
        }
        if (request.getTariffaAbbonamentoId() != null) {
            TariffaAbbonamento tariffa = new TariffaAbbonamento();
            tariffa.setId(request.getTariffaAbbonamentoId());
            abbonamento.setTariffaAbbonamento(tariffa);
        }
        return abbonamento;
    }

    private AbbonamentoResponseDto toResponseDto(Abbonamento abbonamento) {
        return new AbbonamentoResponseDto(abbonamento.getId(), abbonamento.getDataInizio(), abbonamento.getDataFine(),
                abbonamento.getStato(), abbonamento.getImportoTotalePagato(), abbonamento.getImportoResiduo(),
                abbonamento.getUtente() == null ? null : abbonamento.getUtente().getId(),
                abbonamento.getTariffaAbbonamento() == null ? null : abbonamento.getTariffaAbbonamento().getId(),
                abbonamento.getCreatedAt(), abbonamento.getCreatedBy(),
                abbonamento.getUpdatedAt(), abbonamento.getUpdatedBy());
    }
}
