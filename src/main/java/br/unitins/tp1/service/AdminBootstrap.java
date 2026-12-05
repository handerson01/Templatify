package br.unitins.tp1.service;

import java.util.Optional;

import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.eclipse.microprofile.config.inject.ConfigProperty;

@ApplicationScoped
public class AdminBootstrap {

    @Inject
    UsuarioService usuarioService;

    @Inject
    @ConfigProperty(name = "templatify.bootstrap-admin.login")
    Optional<String> login;

    @Inject
    @ConfigProperty(name = "templatify.bootstrap-admin.password")
    Optional<String> senha;

    @Transactional
    void onStart(@Observes StartupEvent event) {
        String configuredLogin = login.orElse("");
        String configuredPassword = senha.orElse("");
        if (configuredLogin.isBlank() && configuredPassword.isBlank()) {
            return;
        }
        if (configuredLogin.isBlank() || configuredPassword.length() < 8) {
            throw new IllegalStateException(
                    "Configure BOOTSTRAP_ADMIN_LOGIN e BOOTSTRAP_ADMIN_PASSWORD (mínimo 8 caracteres).");
        }
        usuarioService.criarAdminInicial(configuredLogin, configuredPassword);
    }
}
