package br.unitins.tp1.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;

import br.unitins.tp1.dto.ListaDesejoItemResponseDTO;
import br.unitins.tp1.model.Categoria;
import br.unitins.tp1.model.Criador;
import br.unitins.tp1.model.Formato;
import br.unitins.tp1.model.ItemListaDesejo;
import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.Precificacao;
import br.unitins.tp1.model.StatusConta;
import br.unitins.tp1.model.Template;
import br.unitins.tp1.model.TemplateArquivo;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.ListaDesejoRepository;
import br.unitins.tp1.repository.TemplateRepository;
import jakarta.ws.rs.NotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListaDesejoServiceTest {

    @Mock
    ListaDesejoRepository repository;

    @Mock
    TemplateRepository templateRepository;

    @Mock
    ClienteAutenticadoService clienteAutenticadoService;

    @InjectMocks
    ListaDesejoServiceImpl service;

    @Test
    void listaApenasOsDesejosDoClienteAutenticadoSemExporUrlDeEntrega() {
        Usuario cliente = cliente(42L);
        TemplateArquivo template = templateArquivo(7L, false);
        template.setArquivoUrl("https://example.com/private-file.zip");

        ItemListaDesejo item = new ItemListaDesejo();
        item.setId(99L);
        item.setUsuario(cliente);
        item.setTemplate(template);
        item.setAdicionadoEm(LocalDateTime.of(2026, 12, 1, 10, 0));

        when(clienteAutenticadoService.obterCliente()).thenReturn(cliente);
        when(repository.findByUsuario(42L)).thenReturn(List.of(item));

        List<ListaDesejoItemResponseDTO> result = service.listarDoClienteAutenticado();

        assertEquals(1, result.size());
        assertEquals(99L, result.get(0).id());
        assertFalse(result.get(0).templateDisponivel());
        assertEquals(7L, result.get(0).template().id());
        assertEquals("ARQUIVO", result.get(0).template().tipo());
        assertFalse(result.get(0).template().toString().contains("private-file"));
        verify(repository).findByUsuario(42L);
    }

    @Test
    void adicionaTemplateAtivoAoClienteDoJwt() {
        Usuario cliente = cliente(42L);
        Template template = templateArquivo(7L, true);
        when(clienteAutenticadoService.obterCliente()).thenReturn(cliente);
        when(templateRepository.findAtivoById(7L)).thenReturn(template);
        when(repository.existsByUsuarioAndTemplate(42L, 7L)).thenReturn(false);

        service.adicionarTemplate(7L);

        ArgumentCaptor<ItemListaDesejo> captor = ArgumentCaptor.forClass(ItemListaDesejo.class);
        verify(repository).persist(captor.capture());
        assertEquals(42L, captor.getValue().getUsuario().getId());
        assertEquals(7L, captor.getValue().getTemplate().getId());
        assertEquals("ARQUIVO", ListaDesejoItemResponseDTO.fromEntity(captor.getValue())
                .template().tipo());
    }

    @Test
    void adicionarNovamenteNaoCriaItemDuplicado() {
        Usuario cliente = cliente(42L);
        when(clienteAutenticadoService.obterCliente()).thenReturn(cliente);
        when(templateRepository.findAtivoById(7L)).thenReturn(templateArquivo(7L, true));
        when(repository.existsByUsuarioAndTemplate(42L, 7L)).thenReturn(true);

        service.adicionarTemplate(7L);

        verify(repository, never()).persist(any(ItemListaDesejo.class));
    }

    @Test
    void naoAdicionaTemplateInativoOuInexistente() {
        when(clienteAutenticadoService.obterCliente()).thenReturn(cliente(42L));
        when(templateRepository.findAtivoById(7L)).thenReturn(null);

        assertThrows(NotFoundException.class, () -> service.adicionarTemplate(7L));
        verify(repository, never()).persist(any(ItemListaDesejo.class));
    }

    @Test
    void removeSomenteItemDaListaDoClienteAutenticado() {
        when(clienteAutenticadoService.obterCliente()).thenReturn(cliente(42L));
        when(repository.deleteByUsuarioAndTemplate(42L, 7L)).thenReturn(true);

        service.removerTemplate(7L);

        verify(repository).deleteByUsuarioAndTemplate(42L, 7L);
    }

    @Test
    void naoRemoveTemplateQueNaoEstaNaListaDoCliente() {
        when(clienteAutenticadoService.obterCliente()).thenReturn(cliente(42L));
        when(repository.deleteByUsuarioAndTemplate(42L, 7L)).thenReturn(false);

        assertThrows(NotFoundException.class, () -> service.removerTemplate(7L));
    }

    private Usuario cliente(Long id) {
        Usuario usuario = new Usuario();
        usuario.setId(id);
        usuario.setPerfis(EnumSet.of(Perfil.CLIENTE));
        usuario.setStatus(StatusConta.ATIVA);
        return usuario;
    }

    private TemplateArquivo templateArquivo(Long id, boolean ativo) {
        TemplateArquivo template = new TemplateArquivo();
        template.setId(id);
        template.setNome("Template teste");
        template.setDescricao("Descricao");
        template.setAtivo(ativo);

        Categoria categoria = new Categoria();
        categoria.setNome("Social");
        template.setCategoria(categoria);

        Criador autor = new Criador();
        autor.setNome("Criador teste");
        template.setAutor(autor);

        Formato formato = new Formato();
        formato.setNome("Canva");
        template.setFormato(formato);

        Precificacao precificacao = new Precificacao();
        precificacao.setValorBase(new BigDecimal("19.90"));
        precificacao.setMoeda("BRL");
        precificacao.setPercentualDesconto(BigDecimal.ZERO);
        template.setPrecificacao(precificacao);
        return template;
    }
}
