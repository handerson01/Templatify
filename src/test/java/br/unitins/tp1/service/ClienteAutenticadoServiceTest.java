package br.unitins.tp1.service;

import java.util.EnumSet;

import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.StatusConta;
import br.unitins.tp1.model.Usuario;
import io.quarkus.security.identity.SecurityIdentity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClienteAutenticadoServiceTest {

    @Mock
    SecurityIdentity identity;

    @Mock
    UsuarioAutenticadoService usuarioAutenticadoService;

    @InjectMocks
    ClienteAutenticadoService service;

    @Test
    void retornaContaClienteAutenticada() {
        Usuario cliente = cliente(42L);
        when(identity.hasRole("CLIENTE")).thenReturn(true);
        when(usuarioAutenticadoService.obter()).thenReturn(cliente);

        assertSame(cliente, service.obterCliente());
        verify(usuarioAutenticadoService).obter();
    }

    @Test
    void rejeitaPerfilSemCliente() {
        when(identity.hasRole("CLIENTE")).thenReturn(false);

        assertThrows(jakarta.ws.rs.ForbiddenException.class, service::obterCliente);
    }

    @Test
    void rejeitaContaAutenticadaSemPerfilCliente() {
        Usuario administrador = new Usuario();
        administrador.setId(42L);
        administrador.setPerfis(EnumSet.of(Perfil.ADM));
        administrador.setStatus(StatusConta.ATIVA);
        when(identity.hasRole("CLIENTE")).thenReturn(true);
        when(usuarioAutenticadoService.obter()).thenReturn(administrador);

        assertThrows(jakarta.ws.rs.NotAuthorizedException.class, service::obterCliente);
    }

    private Usuario cliente(Long id) {
        Usuario usuario = new Usuario();
        usuario.setId(id);
        usuario.setPerfis(EnumSet.of(Perfil.CLIENTE));
        usuario.setStatus(StatusConta.ATIVA);
        return usuario;
    }
}
