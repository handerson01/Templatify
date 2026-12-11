package br.unitins.tp1.service;

import br.unitins.tp1.model.StatusConta;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.UsuarioRepository;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.NotAuthorizedException;
import org.eclipse.microprofile.jwt.JsonWebToken;

@ApplicationScoped
public class UsuarioAutenticadoService {

    @Inject
    JsonWebToken jwt;

    @Inject
    SecurityIdentity identity;

    @Inject
    UsuarioRepository usuarioRepository;

    public Usuario obter() {
        Object claim = jwt.getClaim("userId");
        if (claim == null) {
            throw new NotAuthorizedException("O token não identifica um usuário.");
        }

        Long usuarioId;
        try {
            usuarioId = Long.valueOf(claim.toString());
        } catch (NumberFormatException exception) {
            throw new NotAuthorizedException("Token inválido.");
        }

        Usuario usuario = usuarioRepository.findById(usuarioId);
        if (usuario == null || usuario.getStatus() != StatusConta.ATIVA
                || usuario.getPerfis().stream().noneMatch(perfil -> identity.hasRole(perfil.name()))) {
            throw new NotAuthorizedException("A conta do token não está ativa ou não corresponde aos seus perfis.");
        }
        return usuario;
    }
}
