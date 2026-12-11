package br.unitins.tp1.service;

import java.util.EnumSet;

import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.StatusConta;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.UsuarioRepository;
import io.quarkus.security.identity.SecurityIdentity;
import org.eclipse.microprofile.jwt.JsonWebToken;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioAutenticadoServiceTest {

    @Mock
    JsonWebToken jwt;

    @Mock
    SecurityIdentity identity;

    @Mock
    UsuarioRepository usuarioRepository;

    @InjectMocks
    UsuarioAutenticadoService service;

    @Test
    void resolveContaAtivaPeloUserIdDoToken() {
        Usuario usuario = usuario(42L, Perfil.CLIENTE, StatusConta.ATIVA);
        when(jwt.getClaim("userId")).thenReturn("42");
        when(usuarioRepository.findById(42L)).thenReturn(usuario);
        when(identity.hasRole("CLIENTE")).thenReturn(true);

        assertSame(usuario, service.obter());
    }

    @Test
    void rejeitaTokenSemUserId() {
        when(jwt.getClaim("userId")).thenReturn(null);

        assertThrows(jakarta.ws.rs.NotAuthorizedException.class, service::obter);
    }

    @Test
    void rejeitaUserIdInvalido() {
        when(jwt.getClaim("userId")).thenReturn("nao-numerico");

        assertThrows(jakarta.ws.rs.NotAuthorizedException.class, service::obter);
    }

    @Test
    void rejeitaContaInativa() {
        Usuario usuario = usuario(42L, Perfil.CLIENTE, StatusConta.PENDENTE);
        when(jwt.getClaim("userId")).thenReturn(42L);
        when(usuarioRepository.findById(42L)).thenReturn(usuario);

        assertThrows(jakarta.ws.rs.NotAuthorizedException.class, service::obter);
    }

    @Test
    void rejeitaTokenComPerfilDiferenteDoPersistido() {
        Usuario usuario = usuario(42L, Perfil.CLIENTE, StatusConta.ATIVA);
        when(jwt.getClaim("userId")).thenReturn(42L);
        when(usuarioRepository.findById(42L)).thenReturn(usuario);
        when(identity.hasRole("CLIENTE")).thenReturn(false);

        assertThrows(jakarta.ws.rs.NotAuthorizedException.class, service::obter);
    }

    private Usuario usuario(Long id, Perfil perfil, StatusConta status) {
        Usuario usuario = new Usuario();
        usuario.setId(id);
        usuario.setPerfis(EnumSet.of(perfil));
        usuario.setStatus(status);
        return usuario;
    }
}
