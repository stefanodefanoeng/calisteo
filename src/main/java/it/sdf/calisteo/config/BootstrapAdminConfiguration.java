package it.sdf.calisteo.config;

import it.sdf.calisteo.service.AuthService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BootstrapAdminConfiguration {

    @Bean
    public ApplicationRunner bootstrapFirstAdministrator(AuthService authService,
            @Value("${calisteo.auth.bootstrap-enabled}") boolean enabled,
            @Value("${calisteo.auth.admin-email}") String email,
            @Value("${calisteo.auth.admin-password}") String password) {
        return arguments -> {
            if (!enabled) {
                return;
            }
            if (email == null || email.isBlank() || password == null || password.isBlank()) {
                throw new IllegalStateException(
                        "Bootstrap abilitato ma CALISTEO_ADMIN_EMAIL e CALISTEO_ADMIN_PASSWORD sono mancanti");
            }
            authService.bootstrapAdmin(email, password);
        };
    }
}
