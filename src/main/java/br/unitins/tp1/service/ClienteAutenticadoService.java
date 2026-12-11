package br.unitins.tp1.service;

import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.Usuario;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotAuthorizedException;

@ApplicationScoped
public class ClienteAutenticadoService {

    @Inject
    SecurityIdentity identity;

    @Inject
    UsuarioAutenticadoService usuarioAutenticadoService;

    public Usuario obterCliente() {
        if (!identity.hasRole(Perfil.CLIENTE.name())) {
            throw new ForbiddenException("Somente clientes podem acessar esta operação.");
        }

        Usuario usuario = usuarioAutenticadoService.obter();
        if (!usuario.getPerfis().contains(Perfil.CLIENTE)) {
            throw new NotAuthorizedException("O token não pertence a um cliente ativo.");
        }
        return usuario;
    }
}
