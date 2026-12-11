package br.unitins.tp1.service;

import java.util.EnumSet;
import java.util.List;

import br.unitins.tp1.dto.EnderecoDTO;
import br.unitins.tp1.dto.EnderecoResponseDTO;
import br.unitins.tp1.model.Endereco;
import br.unitins.tp1.model.Estado;
import br.unitins.tp1.model.Municipio;
import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.StatusConta;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.EnderecoRepository;
import br.unitins.tp1.repository.MunicipioRepository;
import br.unitins.tp1.repository.UsuarioRepository;
import io.quarkus.security.identity.SecurityIdentity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EnderecoServiceTest {

    @Mock
    EnderecoRepository enderecoRepository;

    @Mock
    MunicipioRepository municipioRepository;

    @Mock
    UsuarioRepository usuarioRepository;

    @Mock
    ClienteAutenticadoService clienteAutenticadoService;

    @Mock
    SecurityIdentity identity;

    @InjectMocks
    EnderecoServiceImpl service;

    @Test
    void criarAssociaEnderecoAoClienteDoJwt() {
        Usuario cliente = cliente(42L);
        Estado estado = new Estado();
        estado.setId(7L);
        estado.setNome("Tocantins");
        estado.setSigla("TO");

        Municipio municipio = new Municipio();
        municipio.setId(10L);
        municipio.setNome("Palmas");
        municipio.setEstado(estado);

        when(clienteAutenticadoService.obterCliente()).thenReturn(cliente);
        when(municipioRepository.findById(10L)).thenReturn(municipio);
        doAnswer(invocation -> {
            Endereco endereco = invocation.getArgument(0);
            endereco.setId(91L);
            return null;
        }).when(enderecoRepository).persist(any(Endereco.class));

        EnderecoResponseDTO response = service.criar(
                new EnderecoDTO(" Rua das Flores ", "123", null, "Centro", "77000-000", 10L));

        ArgumentCaptor<Endereco> captor = ArgumentCaptor.forClass(Endereco.class);
        verify(enderecoRepository).persist(captor.capture());
        assertEquals(42L, captor.getValue().getCliente().getId());
        assertEquals(10L, captor.getValue().getMunicipio().getId());
        assertEquals(91L, response.id());
        assertEquals(42L, response.idCliente());
        assertEquals("Tocantins", response.estado());
        assertEquals("Rua das Flores", response.logradouro());
    }

    @Test
    void clienteListaSomenteEnderecosAssociadosAoIdDoJwt() {
        Usuario cliente = cliente(42L);
        when(identity.hasRole("ADM")).thenReturn(false);
        when(clienteAutenticadoService.obterCliente()).thenReturn(cliente);
        when(enderecoRepository.findByCliente(42L)).thenReturn(List.of());

        assertEquals(List.of(), service.listarAcessiveis());
        verify(enderecoRepository).findByCliente(42L);
    }

    @Test
    void naoEncontraEnderecoVinculadoAOutroCliente() {
        Usuario cliente = cliente(42L);
        when(identity.hasRole("ADM")).thenReturn(false);
        when(clienteAutenticadoService.obterCliente()).thenReturn(cliente);
        when(enderecoRepository.findByIdAndCliente(99L, 42L)).thenReturn(null);

        assertThrows(jakarta.ws.rs.NotFoundException.class,
                () -> service.buscarAcessivel(99L));
        verify(enderecoRepository).findByIdAndCliente(99L, 42L);
    }

    @Test
    void perfilSemPermissaoNaoPodeConsultarEnderecos() {
        when(identity.hasRole("ADM")).thenReturn(false);
        when(clienteAutenticadoService.obterCliente())
                .thenThrow(new jakarta.ws.rs.ForbiddenException());

        assertThrows(jakarta.ws.rs.ForbiddenException.class, service::listarAcessiveis);
    }

    @Test
    void administradorListaEnderecosDeClientesAtivos() {
        when(identity.hasRole("ADM")).thenReturn(true);
        when(enderecoRepository.findByClientesAtivos()).thenReturn(List.of());

        assertEquals(List.of(), service.listarAcessiveis());
        verify(enderecoRepository).findByClientesAtivos();
    }

    @Test
    void administradorBuscaEnderecoDeQualquerClienteAtivoPorId() {
        Usuario cliente = cliente(42L);
        Endereco endereco = endereco(99L, cliente);
        when(identity.hasRole("ADM")).thenReturn(true);
        when(enderecoRepository.findByIdAndClienteAtivo(99L)).thenReturn(endereco);

        EnderecoResponseDTO response = service.buscarAcessivel(99L);

        assertEquals(99L, response.id());
        assertEquals(42L, response.idCliente());
        verify(enderecoRepository).findByIdAndClienteAtivo(99L);
    }

    @Test
    void administradorListaEnderecosDeUmClienteAtivo() {
        Usuario cliente = cliente(42L);
        when(identity.hasRole("ADM")).thenReturn(true);
        when(usuarioRepository.findById(42L)).thenReturn(cliente);
        when(enderecoRepository.findByCliente(42L)).thenReturn(List.of());

        assertEquals(List.of(), service.listarDoClienteParaAdm(42L));
        verify(enderecoRepository).findByCliente(42L);
    }

    @Test
    void administradorNaoListaEnderecosDeContaSemPerfilCliente() {
        Usuario criador = new Usuario();
        criador.setId(42L);
        criador.setPerfis(EnumSet.of(Perfil.CRIADOR));
        criador.setStatus(StatusConta.ATIVA);
        when(identity.hasRole("ADM")).thenReturn(true);
        when(usuarioRepository.findById(42L)).thenReturn(criador);

        assertThrows(jakarta.ws.rs.NotFoundException.class,
                () -> service.listarDoClienteParaAdm(42L));
    }

    @Test
    void clienteRemoveSomenteEnderecoVinculadoAoJwt() {
        Usuario cliente = cliente(42L);
        Endereco endereco = endereco(99L, cliente);
        when(clienteAutenticadoService.obterCliente()).thenReturn(cliente);
        when(enderecoRepository.findByIdAndCliente(99L, 42L)).thenReturn(endereco);

        service.deletarDoClienteAutenticado(99L);

        verify(enderecoRepository).delete(endereco);
    }

    @Test
    void clienteRecebe404AoTentarRemoverEnderecoDeOutraConta() {
        Usuario cliente = cliente(42L);
        when(clienteAutenticadoService.obterCliente()).thenReturn(cliente);
        when(enderecoRepository.findByIdAndCliente(99L, 42L)).thenReturn(null);

        assertThrows(jakarta.ws.rs.NotFoundException.class,
                () -> service.deletarDoClienteAutenticado(99L));
        verify(enderecoRepository, never()).delete(any(Endereco.class));
    }

    @Test
    void administradorNaoPodeUsarExclusaoDeEnderecoDoCliente() {
        when(clienteAutenticadoService.obterCliente())
                .thenThrow(new jakarta.ws.rs.ForbiddenException());

        assertThrows(jakarta.ws.rs.ForbiddenException.class,
                () -> service.deletarDoClienteAutenticado(99L));
        verify(enderecoRepository, never()).delete(any(Endereco.class));
    }

    private Endereco endereco(Long id, Usuario cliente) {
        Estado estado = new Estado();
        estado.setId(7L);
        estado.setNome("Tocantins");
        estado.setSigla("TO");

        Municipio municipio = new Municipio();
        municipio.setId(10L);
        municipio.setNome("Palmas");
        municipio.setEstado(estado);

        Endereco endereco = new Endereco();
        endereco.setId(id);
        endereco.setCliente(cliente);
        endereco.setMunicipio(municipio);
        endereco.setLogradouro("Rua das Flores");
        endereco.setNumero("123");
        endereco.setBairro("Centro");
        endereco.setCep("77000-000");
        return endereco;
    }

    private Usuario cliente(Long id) {
        Usuario usuario = new Usuario();
        usuario.setId(id);
        usuario.setPerfis(EnumSet.of(Perfil.CLIENTE));
        usuario.setStatus(StatusConta.ATIVA);
        return usuario;
    }
}
