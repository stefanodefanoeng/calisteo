package it.sdf.calisteo.service;

import it.sdf.calisteo.dto.PagamentoRequestDto;
import it.sdf.calisteo.dto.PagamentoResponseDto;
import it.sdf.calisteo.entity.Abbonamento;
import it.sdf.calisteo.entity.Pagamento;
import it.sdf.calisteo.entity.TariffaAbbonamento;
import it.sdf.calisteo.repository.AbbonamentoRepository;
import it.sdf.calisteo.repository.PagamentoRepository;
import it.sdf.calisteo.repository.TariffaAbbonamentoRepository;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PagamentoService {

    private final PagamentoRepository pagamentoRepository;
    private final AbbonamentoRepository abbonamentoRepository;
    private final TariffaAbbonamentoRepository tariffaRepository;

    public PagamentoService(PagamentoRepository pagamentoRepository,
            AbbonamentoRepository abbonamentoRepository,
            TariffaAbbonamentoRepository tariffaRepository) {
        this.pagamentoRepository = pagamentoRepository;
        this.abbonamentoRepository = abbonamentoRepository;
        this.tariffaRepository = tariffaRepository;
    }

    @Transactional
    public PagamentoResponseDto create(PagamentoRequestDto request) {
        validateRequest(request);
        Abbonamento abbonamento = requireAbbonamento(request.getAbbonamentoId());
        TariffaAbbonamento tariffa = requireTariffa(request.getTariffaAbbonamentoId());
        requireMatchingTariff(abbonamento, tariffa);

        List<Pagamento> pagamenti = paymentsFor(abbonamento.getId());
        BigDecimal price = originalPrice(abbonamento, pagamenti);

        Pagamento entity = toEntity(request);
        entity.setAbbonamento(abbonamento);
        entity.setTariffaAbbonamento(tariffa);
        entity.setPrezzoTariffa(price);
        Pagamento saved = pagamentoRepository.save(entity);
        pagamenti = new ArrayList<>(pagamenti);
        pagamenti.add(saved);
        recalculate(abbonamento, pagamenti, price);
        abbonamentoRepository.save(abbonamento);
        return toResponseDto(saved);
    }

    @Transactional
    public PagamentoResponseDto update(Long id, PagamentoRequestDto request) {
        Pagamento entity = requirePagamento(id);
        validateRequest(request);
        Abbonamento oldAbbonamento = entity.getAbbonamento();
        BigDecimal oldPrice = entity.getPrezzoTariffa();
        Abbonamento newAbbonamento = requireAbbonamento(request.getAbbonamentoId());
        TariffaAbbonamento tariffa = requireTariffa(request.getTariffaAbbonamentoId());
        requireMatchingTariff(newAbbonamento, tariffa);

        List<Pagamento> destinationPayments = paymentsFor(newAbbonamento.getId()).stream()
                .filter(pagamento -> !pagamento.getId().equals(id)).toList();
        BigDecimal destinationPrice = newAbbonamento.getId().equals(oldAbbonamento.getId())
                ? oldPrice
                : originalPrice(newAbbonamento, destinationPayments);

        Pagamento updated = toEntity(request);
        entity.setImporto(updated.getImporto());
        entity.setDataPagamento(updated.getDataPagamento());
        entity.setOraPagamento(updated.getOraPagamento());
        entity.setMetodoPagamento(updated.getMetodoPagamento());
        entity.setNote(updated.getNote());
        entity.setAbbonamento(newAbbonamento);
        entity.setTariffaAbbonamento(tariffa);
        entity.setPrezzoTariffa(destinationPrice);
        Pagamento saved = pagamentoRepository.save(entity);

        List<Pagamento> newPayments = new ArrayList<>(destinationPayments);
        newPayments.add(saved);
        recalculate(newAbbonamento, newPayments, destinationPrice);
        abbonamentoRepository.save(newAbbonamento);
        if (!oldAbbonamento.getId().equals(newAbbonamento.getId())) {
            List<Pagamento> oldPayments = paymentsFor(oldAbbonamento.getId());
            recalculate(oldAbbonamento, oldPayments, oldPrice);
            abbonamentoRepository.save(oldAbbonamento);
        }
        return toResponseDto(saved);
    }

    @Transactional
    public void delete(Long id) {
        Pagamento entity = requirePagamento(id);
        Abbonamento abbonamento = entity.getAbbonamento();
        BigDecimal price = entity.getPrezzoTariffa();
        pagamentoRepository.delete(entity);
        List<Pagamento> remaining = paymentsFor(abbonamento.getId());
        recalculate(abbonamento, remaining, price);
        abbonamentoRepository.save(abbonamento);
    }

    @Transactional(readOnly = true)
    public PagamentoResponseDto getById(Long id) {
        return toResponseDto(requirePagamento(id));
    }

    @Transactional(readOnly = true)
    public List<PagamentoResponseDto> getAll() {
        return pagamentoRepository.findAll().stream().map(this::toResponseDto).toList();
    }

    private Pagamento requirePagamento(Long id) {
        return pagamentoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Pagamento non trovato: " + id));
    }

    private void validateRequest(PagamentoRequestDto request) {
        if (request == null || request.getImporto() == null || request.getDataPagamento() == null
                || request.getOraPagamento() == null
                || request.getMetodoPagamento() == null || request.getAbbonamentoId() == null
                || request.getTariffaAbbonamentoId() == null) {
            throw new IllegalArgumentException("Dati obbligatori del pagamento mancanti");
        }
        if (request.getImporto().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("L'importo del pagamento deve essere maggiore di zero");
        }
    }

    private Abbonamento requireAbbonamento(Long id) {
        return abbonamentoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Abbonamento non trovato: " + id));
    }

    private TariffaAbbonamento requireTariffa(Long id) {
        return tariffaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Tariffa non trovata: " + id));
    }

    private void requireMatchingTariff(Abbonamento abbonamento, TariffaAbbonamento tariffa) {
        if (abbonamento.getTariffaAbbonamento() == null
                || !abbonamento.getTariffaAbbonamento().getId().equals(tariffa.getId())) {
            throw new IllegalArgumentException("Il pagamento deve riferirsi alla tariffa dell'abbonamento");
        }
    }

    private List<Pagamento> paymentsFor(Long abbonamentoId) {
        return pagamentoRepository.findAll().stream()
                .filter(pagamento -> pagamento.getAbbonamento() != null
                        && abbonamentoId.equals(pagamento.getAbbonamento().getId()))
                .toList();
    }

    private BigDecimal originalPrice(Abbonamento abbonamento, List<Pagamento> pagamenti) {
        if (!pagamenti.isEmpty()) {
            return pagamenti.getFirst().getPrezzoTariffa();
        }
        return zeroIfNull(abbonamento.getImportoTotalePagato())
                .add(zeroIfNull(abbonamento.getImportoResiduo()));
    }

    private BigDecimal totalPaid(List<Pagamento> pagamenti) {
        return pagamenti.stream().map(Pagamento::getImporto).map(this::zeroIfNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void recalculate(Abbonamento abbonamento, List<Pagamento> pagamenti, BigDecimal price) {
        abbonamento.setImportoTotalePagato(totalPaid(pagamenti));
        abbonamento.setImportoResiduo(price.subtract(abbonamento.getImportoTotalePagato()));
    }

    private BigDecimal zeroIfNull(BigDecimal amount) {
        return amount == null ? BigDecimal.ZERO : amount;
    }

    private Pagamento toEntity(PagamentoRequestDto request) {
        Pagamento pagamento = new Pagamento(request.getImporto(), request.getPrezzoTariffa(),
                request.getDataPagamento(), request.getOraPagamento(), request.getMetodoPagamento(),
                request.getNote(), null, null);
        if (request.getAbbonamentoId() != null) {
            Abbonamento abbonamento = new Abbonamento();
            abbonamento.setId(request.getAbbonamentoId());
            pagamento.setAbbonamento(abbonamento);
        }
        if (request.getTariffaAbbonamentoId() != null) {
            TariffaAbbonamento tariffa = new TariffaAbbonamento();
            tariffa.setId(request.getTariffaAbbonamentoId());
            pagamento.setTariffaAbbonamento(tariffa);
        }
        return pagamento;
    }

    private PagamentoResponseDto toResponseDto(Pagamento pagamento) {
        return new PagamentoResponseDto(pagamento.getId(), pagamento.getImporto(), pagamento.getPrezzoTariffa(),
                pagamento.getDataPagamento(), pagamento.getOraPagamento(), pagamento.getMetodoPagamento(), pagamento.getNote(),
                pagamento.getAbbonamento() == null ? null : pagamento.getAbbonamento().getId(),
                pagamento.getTariffaAbbonamento() == null ? null : pagamento.getTariffaAbbonamento().getId(),
                pagamento.getCreatedAt(), pagamento.getCreatedBy(),
                pagamento.getUpdatedAt(), pagamento.getUpdatedBy());
    }
}
