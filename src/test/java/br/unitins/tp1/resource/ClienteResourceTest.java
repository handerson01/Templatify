package br.unitins.tp1.resource;

import java.util.EnumSet;
import java.util.List;

import br.unitins.tp1.dto.ClienteResponseDTO;
import br.unitins.tp1.dto.PaginaResponseDTO;
import br.unitins.tp1.dto.PaginacaoQueryDTO;
import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.StatusConta;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.service.UsuarioService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClienteResourceTest {

    @Mock
    UsuarioService usuarioService;

    @InjectMocks
    ClienteResource resource;

    @Test
    void listarRetornaResumoAdministrativoSemSenha() {
        Usuario cliente = new Usuario();
        cliente.setId(42L);
        cliente.setLogin("cliente");
        cliente.setNome("Cliente Um");
        cliente.setEmail("cliente@example.com");
        cliente.setTelefone("63999999999");
        cliente.setCpf("52998224725");
        cliente.setSenha("hash-que-nao-deve-ser-exposto");
        cliente.setPerfis(EnumSet.of(Perfil.CLIENTE, Perfil.CRIADOR));
        cliente.setStatus(StatusConta.ATIVA);
        PaginaResponseDTO<Usuario> pagina =
                PaginaResponseDTO.de(List.of(cliente), 0, 20, 1);
        when(usuarioService.listarClientesPaginado(0, 20)).thenReturn(pagina);

        PaginaResponseDTO<ClienteResponseDTO> result =
                resource.listar(new PaginacaoQueryDTO());

        assertEquals(1, result.conteudo().size());
        assertEquals(42L, result.conteudo().getFirst().usuarioId());
        assertEquals("cliente", result.conteudo().getFirst().login());
        assertEquals("52998224725", result.conteudo().getFirst().cpf());
        assertEquals(StatusConta.ATIVA, result.conteudo().getFirst().status());
        assertEquals(2, result.conteudo().getFirst().perfis().size());
        verify(usuarioService).listarClientesPaginado(0, 20);
    }
}
