package it.sdf.calisteo.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.tags.Tag;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.responses.ApiResponse;
import org.springdoc.core.customizers.OperationCustomizer;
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
    public OperationCustomizer authenticationErrorResponses() {
        return (operation, handlerMethod) -> {
            operation.getResponses().addApiResponse("401", new ApiResponse()
                    .description("Autenticazione richiesta o token non valido/scaduto."));
            operation.getResponses().addApiResponse("403", new ApiResponse()
                    .description("Ruolo o appartenenza alla risorsa non autorizzati."));
            return operation;
        };
    }

    @Bean
    public OpenAPI calisteoOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Calisteo API")
                        .version("v1")
                        .description(
                                "API REST autenticata per la gestione di utenti, abbonamenti, corsi e allenamenti. "
                                        + "Le API protette richiedono un access token JWT Bearer; le operazioni che "
                                        + "usano il cookie di refresh richiedono il token CSRF X-XSRF-TOKEN. "
                                        + "Gli endpoint di autenticazione sono descritti separatamente."))
                .components(new Components().addSecuritySchemes("bearerAuth",
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")))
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
