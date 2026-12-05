package br.unitins.tp1.service;

import java.time.Instant;
import java.util.Set;

import br.unitins.tp1.model.Usuario;
import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;

@ApplicationScoped
public class TokenService {

    @Inject
    @ConfigProperty(name = "mp.jwt.verify.issuer")
    String issuer;

    public String gerarToken(Usuario usuario) {
        Instant now = Instant.now();
        Set<String> perfis = usuario.getPerfis().stream()
                .map(Enum::name)
                .collect(java.util.stream.Collectors.toUnmodifiableSet());

        var token = Jwt.issuer(issuer)
                .upn(usuario.getLogin())
                .subject(usuario.getId().toString())
                .groups(perfis)
                .issuedAt(now)
                .expiresAt(now.plusSeconds(3600))
                .claim("aud", "templatify-api")
                .claim("userId", usuario.getId());

        if (usuario.getCriador() != null) {
            token.claim("criadorId", usuario.getCriador().getId());
        }

        return token.sign();
    }
}
