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

    @Inject
    @ConfigProperty(name = "templatify.bootstrap-admin.enabled", defaultValue = "false")
    boolean enabled;

    @Inject
    @ConfigProperty(name = "templatify.bootstrap-admin.required", defaultValue = "false")
    boolean required;

    @Inject
    @ConfigProperty(name = "templatify.bootstrap-admin.minimum-password-length", defaultValue = "8")
    int tamanhoMinimoSenha;

    @Transactional
    void onStart(@Observes StartupEvent event) {
        if (!enabled) {
            return;
        }

        String configuredLogin = login.orElse("").trim();
        String configuredPassword = senha.orElse("");
        validarCredenciais(configuredLogin, configuredPassword, required, tamanhoMinimoSenha);
        if (configuredLogin.isBlank()) {
            return;
        }
        usuarioService.criarAdminInicial(configuredLogin, configuredPassword);
    }

    static void validarCredenciais(String login, String senha, boolean required, int tamanhoMinimoSenha) {
        if (!required && login.isBlank() && senha.isBlank()) {
            return;
        }
        if (login.isBlank() || senha.isBlank() || senha.length() < tamanhoMinimoSenha) {
            throw new IllegalStateException(
                    "Configure BOOTSTRAP_ADMIN_LOGIN e BOOTSTRAP_ADMIN_PASSWORD (mínimo %d caracteres)."
                            .formatted(tamanhoMinimoSenha));
        }
    }
}
