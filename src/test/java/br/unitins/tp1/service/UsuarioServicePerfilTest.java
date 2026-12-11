package br.unitins.tp1.service;

import java.util.EnumSet;
import java.util.List;

import br.unitins.tp1.dto.AtualizarPerfilDTO;
import br.unitins.tp1.model.Criador;
import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.StatusConta;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.CriadorRepository;
import br.unitins.tp1.repository.UsuarioRepository;
import jakarta.ws.rs.WebApplicationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServicePerfilTest {

    @Mock
    UsuarioRepository usuarioRepository;

    @Mock
    CriadorRepository criadorRepository;

    @Mock
    TokenService tokenService;

    @InjectMocks
    UsuarioService service;

    @Test
    void atualizaDadosPessoaisSemModificarSenhaOuPerfis() {
        Usuario usuario = usuario();
        Criador criador = new Criador();
        criador.setNome("Marca pública");
        usuario.setCriador(criador);
        when(usuarioRepository.findById(42L)).thenReturn(usuario);
        when(usuarioRepository.emailEmUsoPorOutraConta("pessoa@example.com", 42L)).thenReturn(false);
        when(usuarioRepository.cpfEmUsoPorOutraConta("52998224725", 42L)).thenReturn(false);

        Usuario atualizado = service.atualizarPerfil(42L,
                new AtualizarPerfilDTO(" Nome Pessoal ", " PESSOA@EXAMPLE.COM ",
                        "(63) 99999-9999", "529.982.247-25"));

        assertEquals("Nome Pessoal", atualizado.getNome());
        assertEquals("pessoa@example.com", atualizado.getEmail());
        assertEquals("(63) 99999-9999", atualizado.getTelefone());
        assertEquals("52998224725", atualizado.getCpf());
        assertEquals("hash-existente", atualizado.getSenha());
        assertEquals(EnumSet.of(Perfil.CRIADOR, Perfil.CLIENTE), atualizado.getPerfis());
        assertEquals("Marca pública", atualizado.getCriador().getNome());
        verify(usuarioRepository).emailEmUsoPorOutraConta("pessoa@example.com", 42L);
    }

    @Test
    void rejeitaEmailQuePertenceAOutraConta() {
        when(usuarioRepository.findById(42L)).thenReturn(usuario());
        when(usuarioRepository.emailEmUsoPorOutraConta("pessoa@example.com", 42L)).thenReturn(true);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> service.atualizarPerfil(42L,
                        new AtualizarPerfilDTO("Nome", "pessoa@example.com", "63999999999",
                                "52998224725")));

        assertEquals(409, exception.getResponse().getStatus());
    }

    @Test
    void rejeitaCpfQuePertenceAOutraConta() {
        when(usuarioRepository.findById(42L)).thenReturn(usuario());
        when(usuarioRepository.emailEmUsoPorOutraConta("pessoa@example.com", 42L)).thenReturn(false);
        when(usuarioRepository.cpfEmUsoPorOutraConta("52998224725", 42L)).thenReturn(true);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> service.atualizarPerfil(42L,
                        new AtualizarPerfilDTO("Nome", "pessoa@example.com", "63999999999",
                                "52998224725")));

        assertEquals(409, exception.getResponse().getStatus());
    }

    @Test
    void rejeitaContaInexistenteOuInativa() {
        when(usuarioRepository.findById(42L)).thenReturn(null);

        assertThrows(jakarta.ws.rs.NotFoundException.class,
                () -> service.atualizarPerfil(42L,
                        new AtualizarPerfilDTO("Nome", "pessoa@example.com", "63999999999",
                                "52998224725")));
    }

    @Test
    void listaContasComPerfilClientePeloRepositorio() {
        List<Usuario> clientes = List.of(usuario());
        when(usuarioRepository.findClientes()).thenReturn(clientes);

        assertEquals(clientes, service.listarClientes());
        verify(usuarioRepository).findClientes();
    }

    private Usuario usuario() {
        Usuario usuario = new Usuario();
        usuario.setId(42L);
        usuario.setLogin("conta");
        usuario.setSenha("hash-existente");
        usuario.setPerfis(EnumSet.of(Perfil.CRIADOR, Perfil.CLIENTE));
        usuario.setStatus(StatusConta.ATIVA);
        return usuario;
    }
}
