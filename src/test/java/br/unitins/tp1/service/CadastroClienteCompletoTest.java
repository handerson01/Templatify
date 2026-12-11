package br.unitins.tp1.service;

import java.util.Optional;

import br.unitins.tp1.dto.CadastroClienteCompletoDTO;
import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.CriadorRepository;
import br.unitins.tp1.repository.UsuarioRepository;
import jakarta.ws.rs.WebApplicationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CadastroClienteCompletoTest {

    @Mock
    UsuarioRepository usuarioRepository;

    @Mock
    CriadorRepository criadorRepository;

    @Mock
    TokenService tokenService;

    @InjectMocks
    UsuarioService service;

    @Test
    void cadastraClienteCompletoComDadosNormalizadosESenhaHash() {
        when(usuarioRepository.findByLogin("cliente-completo")).thenReturn(Optional.empty());
        when(usuarioRepository.findByEmail("pessoa@example.com")).thenReturn(Optional.empty());
        when(usuarioRepository.cpfEmUso("52998224725")).thenReturn(false);

        Usuario criado = service.cadastrarClienteCompleto(new CadastroClienteCompletoDTO(
                " cliente-completo ",
                "senha-segura-123",
                " Nome Pessoal ",
                " PESSOA@EXAMPLE.COM ",
                "(63) 99999-9999",
                "529.982.247-25"));

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).persist(captor.capture());
        Usuario persistido = captor.getValue();
        assertEquals("cliente-completo", persistido.getLogin());
        assertEquals("Nome Pessoal", persistido.getNome());
        assertEquals("pessoa@example.com", persistido.getEmail());
        assertEquals("(63) 99999-9999", persistido.getTelefone());
        assertEquals("52998224725", persistido.getCpf());
        assertTrue(persistido.getPerfis().contains(Perfil.CLIENTE));
        assertEquals(1, persistido.getPerfis().size());
        assertTrue(Usuario.validarSenha("senha-segura-123", persistido.getSenha()));
        assertEquals(persistido, criado);
    }

    @Test
    void rejeitaEmailJaCadastrado() {
        when(usuarioRepository.findByLogin("cliente-completo")).thenReturn(Optional.empty());
        when(usuarioRepository.findByEmail("pessoa@example.com")).thenReturn(Optional.of(new Usuario()));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> service.cadastrarClienteCompleto(dto()));

        assertEquals(409, exception.getResponse().getStatus());
        verify(usuarioRepository, never()).persist(any(Usuario.class));
    }

    @Test
    void rejeitaCpfJaCadastrado() {
        when(usuarioRepository.findByLogin("cliente-completo")).thenReturn(Optional.empty());
        when(usuarioRepository.findByEmail("pessoa@example.com")).thenReturn(Optional.empty());
        when(usuarioRepository.cpfEmUso("52998224725")).thenReturn(true);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> service.cadastrarClienteCompleto(dto()));

        assertEquals(409, exception.getResponse().getStatus());
        verify(usuarioRepository, never()).persist(any(Usuario.class));
    }

    private CadastroClienteCompletoDTO dto() {
        return new CadastroClienteCompletoDTO(
                "cliente-completo",
                "senha-segura-123",
                "Nome Pessoal",
                "pessoa@example.com",
                "(63) 99999-9999",
                "529.982.247-25");
    }
}
