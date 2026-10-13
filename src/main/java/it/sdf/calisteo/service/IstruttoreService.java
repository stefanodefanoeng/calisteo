package it.sdf.calisteo.service;

import it.sdf.calisteo.entity.Utente;
import it.sdf.calisteo.entity.enums.Ruolo;
import it.sdf.calisteo.repository.UtenteRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class IstruttoreService {

    private final UtenteRepository utenteRepository;

    public IstruttoreService(UtenteRepository utenteRepository) {
        this.utenteRepository = utenteRepository;
    }

    @Transactional(readOnly = true)
    public Utente requireIstruttore(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("L'ID dell'istruttore deve essere positivo");
        }
        Utente utente = utenteRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Istruttore non trovato: " + id));
        if (utente.getRuolo() != Ruolo.ISTRUTTORE) {
            throw new IllegalArgumentException("L'utente indicato non ha ruolo ISTRUTTORE");
        }
        return utente;
    }
}
