package it.sdf.calisteo.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.tags.Tag;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configura metadati, titolo e categorie della documentazione OpenAPI della
 * palestra.
 */
@Configuration
public class OpenApiConfiguration {

    @Bean
    public OpenAPI calisteoOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Calisteo API")
                        .version("v1")
                        .description(
                                "API REST per la gestione di utenti, abbonamenti, corsi e allenamenti della palestra. "
                                        + "Gli ID istruttore sono validati per ruolo e associazione, ma non autenticano "
                                        + "il chiamante: autenticazione e autorizzazione non sono ancora implementate."))
                .tags(List.of(
                        new Tag().name("Utenti").description("Gestione di clienti, istruttori e amministratori."),
                        new Tag().name("Abbonamenti").description("Gestione degli abbonamenti e del relativo stato."),
                        new Tag().name("Pagamenti").description("Registrazione e consultazione dei pagamenti."),
                        new Tag().name("Tariffe").description("Gestione del listino delle tariffe di abbonamento."),
                        new Tag().name("Corsi").description("Gestione della configurazione dei corsi ricorrenti."),
                        new Tag().name("Lezioni").description("Gestione delle singole lezioni pianificate."),
                        new Tag().name("Prenotazioni").description("Gestione delle prenotazioni delle lezioni."),
                        new Tag().name("Schede allenamento").description("Bozze e schede create dagli istruttori per i clienti."),
                        new Tag().name("Esercizi").description("Consultazione e gestione del catalogo degli esercizi."),
                        new Tag().name("Esercizi scheda")
                                .description("Gestione degli esercizi configurati nelle schede.")));
    }
}
