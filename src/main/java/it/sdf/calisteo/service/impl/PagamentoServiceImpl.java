package it.sdf.calisteo.service.impl;

import it.sdf.calisteo.dto.request.PagamentoRequestDto;
import it.sdf.calisteo.dto.response.PagamentoResponseDto;
import it.sdf.calisteo.entity.Abbonamento;
import it.sdf.calisteo.entity.Pagamento;
import it.sdf.calisteo.entity.TariffaAbbonamento;
import it.sdf.calisteo.mapper.PagamentoMapper;
import it.sdf.calisteo.repository.AbbonamentoRepository;
import it.sdf.calisteo.repository.PagamentoRepository;
import it.sdf.calisteo.repository.TariffaAbbonamentoRepository;
import it.sdf.calisteo.service.PagamentoService;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PagamentoServiceImpl implements PagamentoService {

    private final PagamentoRepository pagamentoRepository;
    private final AbbonamentoRepository abbonamentoRepository;
    private final TariffaAbbonamentoRepository tariffaRepository;

    public PagamentoServiceImpl(PagamentoRepository pagamentoRepository,
            AbbonamentoRepository abbonamentoRepository,
            TariffaAbbonamentoRepository tariffaRepository) {
        this.pagamentoRepository = pagamentoRepository;
        this.abbonamentoRepository = abbonamentoRepository;
        this.tariffaRepository = tariffaRepository;
    }

    @Override
    @Transactional
    public PagamentoResponseDto create(PagamentoRequestDto request) {
        validateRequest(request);
        Abbonamento abbonamento = requireAbbonamento(request.getAbbonamentoId());
        TariffaAbbonamento tariffa = requireTariffa(request.getTariffaAbbonamentoId());
        requireMatchingTariff(abbonamento, tariffa);

        List<Pagamento> pagamenti = paymentsFor(abbonamento.getId());
        BigDecimal price = originalPrice(abbonamento, pagamenti);

        Pagamento entity = PagamentoMapper.toEntity(request);
        entity.setAbbonamento(abbonamento);
        entity.setTariffaAbbonamento(tariffa);
        entity.setPrezzoTariffa(price);
        Pagamento saved = pagamentoRepository.save(entity);
        pagamenti = new ArrayList<>(pagamenti);
        pagamenti.add(saved);
        recalculate(abbonamento, pagamenti, price);
        abbonamentoRepository.save(abbonamento);
        return PagamentoMapper.toResponseDto(saved);
    }

    @Override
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

        Pagamento updated = PagamentoMapper.toEntity(request);
        entity.setImporto(updated.getImporto());
        entity.setDataPagamento(updated.getDataPagamento());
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
        return PagamentoMapper.toResponseDto(saved);
    }

    @Override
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

    @Override
    @Transactional(readOnly = true)
    public PagamentoResponseDto getById(Long id) {
        return PagamentoMapper.toResponseDto(requirePagamento(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PagamentoResponseDto> getAll() {
        return pagamentoRepository.findAll().stream().map(PagamentoMapper::toResponseDto).toList();
    }

    private Pagamento requirePagamento(Long id) {
        return pagamentoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Pagamento non trovato: " + id));
    }

    private void validateRequest(PagamentoRequestDto request) {
        if (request == null || request.getImporto() == null || request.getDataPagamento() == null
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
}
