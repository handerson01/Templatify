package br.unitins.tp1.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;

import br.unitins.tp1.dto.CompraDTO;
import br.unitins.tp1.dto.CompraResponseDTO;
import br.unitins.tp1.model.Compra;
import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.Precificacao;
import br.unitins.tp1.model.StatusCompra;
import br.unitins.tp1.model.StatusConta;
import br.unitins.tp1.model.Template;
import br.unitins.tp1.model.TemplateArquivo;
import br.unitins.tp1.model.TemplateNuvem;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.CompraRepository;
import br.unitins.tp1.repository.TemplateRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CompraServiceTest {

    @Mock
    CompraRepository compraRepository;

    @Mock
    TemplateRepository templateRepository;

    @Mock
    ClienteAutenticadoService clienteAutenticadoService;

    @InjectMocks
    CompraServiceImpl service;

    @Test
    void compraSimuladaConfirmaItensComPrecoCalculadoDoBanco() {
        Usuario cliente = cliente(42L);
        Template arquivo = templateArquivo(7L, "Template arquivo",
                precificacao("10.00", "BRL", "10.00", true));
        Template nuvem = templateNuvem(8L, "Template nuvem",
                precificacao("20.00", "BRL", "0.00", false));
        when(clienteAutenticadoService.obterCliente()).thenReturn(cliente);
        when(templateRepository.findAtivoById(7L)).thenReturn(arquivo);
        when(templateRepository.findAtivoById(8L)).thenReturn(nuvem);
        doAnswer(invocation -> {
            Compra compra = invocation.getArgument(0);
            compra.setId(100L);
            return null;
        }).when(compraRepository).persist(any(Compra.class));

        CompraResponseDTO response = service.comprar(new CompraDTO(List.of(7L, 8L)));

        ArgumentCaptor<Compra> captor = ArgumentCaptor.forClass(Compra.class);
        verify(compraRepository).persist(captor.capture());
        Compra compraPersistida = captor.getValue();
        assertEquals(42L, compraPersistida.getCliente().getId());
        assertEquals(StatusCompra.CONFIRMADA, response.status());
        assertEquals(0, new BigDecimal("29.00").compareTo(response.valorTotal()));
        assertEquals("BRL", response.moeda());
        assertEquals(2, response.itens().size());
        assertEquals(7L, response.itens().get(0).idTemplate());
        assertEquals("ARQUIVO", response.itens().get(0).tipo());
        assertEquals("Template arquivo", response.itens().get(0).nomeTemplate());
        assertEquals(0, new BigDecimal("9.00").compareTo(response.itens().get(0).valorUnitario()));
        assertEquals("https://example.com/template.zip", response.itens().get(0).urlEntrega());
        assertEquals(1_024_000L, response.itens().get(0).tamanhoBytes());
        assertEquals(0, new BigDecimal("1.02").compareTo(response.itens().get(0).tamanhoMb()));
        assertEquals("NUVEM", response.itens().get(1).tipo());
        assertEquals("https://example.com/template-cloud", response.itens().get(1).urlEntrega());
        assertEquals("Canva", response.itens().get(1).plataforma());
        assertEquals(Boolean.TRUE, response.itens().get(1).requerContaPaga());
        assertNotNull(response.dataCompra());
    }

    @Test
    void rejeitaIdsDeTemplateDuplicadosNaMesmaCompra() {
        when(clienteAutenticadoService.obterCliente()).thenReturn(cliente(42L));

        assertThrows(jakarta.ws.rs.BadRequestException.class,
                () -> service.comprar(new CompraDTO(List.of(7L, 7L))));
        verify(compraRepository, never()).persist(any(Compra.class));
    }

    @Test
    void rejeitaCompraSemItens() {
        when(clienteAutenticadoService.obterCliente()).thenReturn(cliente(42L));

        assertThrows(jakarta.ws.rs.BadRequestException.class,
                () -> service.comprar(new CompraDTO(List.of())));
        verify(compraRepository, never()).persist(any(Compra.class));
    }

    @Test
    void naoCompraTemplateInexistenteOuInativo() {
        when(clienteAutenticadoService.obterCliente()).thenReturn(cliente(42L));
        when(templateRepository.findAtivoById(7L)).thenReturn(null);

        assertThrows(jakarta.ws.rs.NotFoundException.class,
                () -> service.comprar(new CompraDTO(List.of(7L))));
        verify(compraRepository, never()).persist(any(Compra.class));
    }

    @Test
    void rejeitaItensComMoedasDiferentesNaMesmaCompra() {
        when(clienteAutenticadoService.obterCliente()).thenReturn(cliente(42L));
        when(templateRepository.findAtivoById(7L)).thenReturn(
                templateArquivo(7L, "Arquivo", precificacao("10.00", "BRL", "0.00", false)));
        when(templateRepository.findAtivoById(8L)).thenReturn(
                templateNuvem(8L, "Nuvem", precificacao("20.00", "USD", "0.00", false)));

        assertThrows(jakarta.ws.rs.BadRequestException.class,
                () -> service.comprar(new CompraDTO(List.of(7L, 8L))));
        verify(compraRepository, never()).persist(any(Compra.class));
    }

    @Test
    void historicoListaSomenteComprasDoClienteAutenticado() {
        Usuario cliente = cliente(42L);
        when(clienteAutenticadoService.obterCliente()).thenReturn(cliente);
        when(compraRepository.findByCliente(42L)).thenReturn(List.of());

        assertEquals(List.of(), service.listarHistorico());
        verify(compraRepository).findByCliente(42L);
    }

    @Test
    void clienteNaoBuscaCompraDeOutraConta() {
        when(clienteAutenticadoService.obterCliente()).thenReturn(cliente(42L));
        when(compraRepository.findByIdAndCliente(100L, 42L)).thenReturn(null);

        assertThrows(jakarta.ws.rs.NotFoundException.class, () -> service.buscarPorId(100L));
        verify(compraRepository).findByIdAndCliente(100L, 42L);
    }

    private Usuario cliente(Long id) {
        Usuario cliente = new Usuario();
        cliente.setId(id);
        cliente.setPerfis(EnumSet.of(Perfil.CLIENTE));
        cliente.setStatus(StatusConta.ATIVA);
        return cliente;
    }

    private TemplateArquivo templateArquivo(Long id, String nome, Precificacao precificacao) {
        TemplateArquivo template = new TemplateArquivo();
        template.setId(id);
        template.setNome(nome);
        template.setAtivo(true);
        template.setPrecificacao(precificacao);
        template.setArquivoUrl("https://example.com/template.zip");
        template.setTamanhoBytes(1_024_000L);
        return template;
    }

    private TemplateNuvem templateNuvem(Long id, String nome, Precificacao precificacao) {
        TemplateNuvem template = new TemplateNuvem();
        template.setId(id);
        template.setNome(nome);
        template.setAtivo(true);
        template.setPrecificacao(precificacao);
        template.setUrlAcesso("https://example.com/template-cloud");
        template.setPlataforma("Canva");
        template.setRequerContaPaga(true);
        return template;
    }

    private Precificacao precificacao(String valorBase, String moeda, String percentual, boolean promocaoAtiva) {
        Precificacao precificacao = new Precificacao();
        precificacao.setValorBase(new BigDecimal(valorBase));
        precificacao.setMoeda(moeda);
        precificacao.setPercentualDesconto(new BigDecimal(percentual));
        if (promocaoAtiva) {
            precificacao.setInicioPromocao(LocalDateTime.now().minusDays(1));
            precificacao.setFimPromocao(LocalDateTime.now().plusDays(1));
        }
        return precificacao;
    }
}
