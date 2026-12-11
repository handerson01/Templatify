package br.unitins.tp1.service;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;

import io.quarkus.arc.profile.IfBuildProfile;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;

@ApplicationScoped
@IfBuildProfile("prod")
public class ProductionSecurityValidator {

    static final int TAMANHO_MINIMO_SENHA_BANCO = 16;

    @Inject
    @ConfigProperty(name = "quarkus.datasource.password")
    String senhaBanco;

    @Inject
    @ConfigProperty(name = "quarkus.http.cors.origins")
    List<String> origensCors;

    @Inject
    @ConfigProperty(name = "mp.jwt.verify.publickey.location")
    String localizacaoChavePublica;

    @Inject
    @ConfigProperty(name = "smallrye.jwt.sign.key.location")
    String localizacaoChavePrivada;

    void onStart(@Observes StartupEvent event) {
        validarSenhaBanco(senhaBanco);
        validarChavesJwt(localizacaoChavePrivada, localizacaoChavePublica);
        validarOrigensCors(origensCors);
    }

    static void validarSenhaBanco(String senha) {
        if (senha == null || senha.isBlank() || senha.length() < TAMANHO_MINIMO_SENHA_BANCO) {
            throw new IllegalStateException(
                    "DB_PASSWORD deve ter pelo menos %d caracteres em produção."
                            .formatted(TAMANHO_MINIMO_SENHA_BANCO));
        }
    }

    static void validarChavesJwt(String chavePrivada, String chavePublica) {
        if (chavePrivada == null || chavePrivada.isBlank()
                || chavePublica == null || chavePublica.isBlank()) {
            throw new IllegalStateException(
                    "Defina JWT_PRIVATE_KEY_LOCATION e JWT_PUBLIC_KEY_LOCATION em produção.");
        }
        if (chavePrivada.trim().equals(chavePublica.trim())) {
            throw new IllegalStateException(
                    "A chave JWT privada e a pública precisam usar locais diferentes.");
        }
    }

    static void validarOrigensCors(List<String> origens) {
        if (origens == null || origens.isEmpty()) {
            throw new IllegalStateException(
                    "CORS_ALLOWED_ORIGINS deve conter ao menos uma origem HTTPS em produção.");
        }

        for (String origem : origens) {
            if (!ehOrigemHttpsValida(origem)) {
                throw new IllegalStateException(
                        "CORS_ALLOWED_ORIGINS aceita somente origens HTTPS exatas, sem caminho ou curinga.");
            }
        }
    }

    private static boolean ehOrigemHttpsValida(String origem) {
        if (origem == null || origem.isBlank() || origem.contains("*")) {
            return false;
        }

        try {
            URI uri = new URI(origem);
            return "https".equalsIgnoreCase(uri.getScheme())
                    && uri.getHost() != null
                    && uri.getUserInfo() == null
                    && (uri.getRawPath() == null || uri.getRawPath().isEmpty())
                    && uri.getRawQuery() == null
                    && uri.getRawFragment() == null;
        } catch (URISyntaxException exception) {
            return false;
        }
    }
}
