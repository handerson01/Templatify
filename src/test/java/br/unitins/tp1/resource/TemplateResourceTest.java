package br.unitins.tp1.resource;

import br.unitins.tp1.dto.PaginaResponseDTO;
import br.unitins.tp1.dto.PaginacaoQueryDTO;
import br.unitins.tp1.dto.TemplateResponseDTO;
import br.unitins.tp1.service.TemplateAccessService;
import br.unitins.tp1.service.TemplateService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TemplateResourceTest {

    @Mock
    TemplateService service;

    @Mock
    TemplateAccessService accessService;

    @InjectMocks
    TemplateResource resource;

    @Test
    void consultasDelegamAoServiceERetornamResultados() {
        TemplateResponseDTO template = new TemplateResponseDTO(
                6L, "Template", "Descrição", true, 1L, 2L, 3L, 4L);
        List<TemplateResponseDTO> templates = List.of(template);
        BigDecimal preco = new BigDecimal("19.90");
        PaginaResponseDTO<TemplateResponseDTO> pagina =
                PaginaResponseDTO.de(templates, 0, 20, templates.size());
        when(service.findAllPaginado(0, 20)).thenReturn(pagina);
        when(service.findById(6L)).thenReturn(template);
        when(service.findByNomePaginado("nome", 0, 20)).thenReturn(pagina);
        when(service.findByDescricaoPaginado("descricao", 0, 20)).thenReturn(pagina);
        when(service.findByCategoriaPaginado("categoria", 0, 20)).thenReturn(pagina);
        when(service.findByFormatoPaginado("formato", 0, 20)).thenReturn(pagina);
        when(service.findByAutorPaginado("autor", 0, 20)).thenReturn(pagina);
        when(service.findByPrecoPaginado(preco, 0, 20)).thenReturn(pagina);
        when(service.findByImagemUrlPaginado("imagem", 0, 20)).thenReturn(pagina);
        PaginacaoQueryDTO paginacao = new PaginacaoQueryDTO();

        assertSame(pagina, resource.listar(paginacao));
        assertSame(template, resource.buscarPorId(6L));
        assertSame(pagina, resource.buscarPornome("nome", paginacao));
        assertSame(pagina, resource.buscarPorDescricao("descricao", paginacao));
        assertSame(pagina, resource.buscarPorCategoria("categoria", paginacao));
        assertSame(pagina, resource.buscarPorFormato("formato", paginacao));
        assertSame(pagina, resource.buscarPorAutor("autor", paginacao));
        assertSame(pagina, resource.buscarPorPreco(preco, paginacao));
        assertSame(pagina, resource.buscarPorImagemUrl("imagem", paginacao));

        verify(service).findAllPaginado(0, 20);
        verify(service).findById(6L);
        verify(service).findByNomePaginado("nome", 0, 20);
        verify(service).findByDescricaoPaginado("descricao", 0, 20);
        verify(service).findByCategoriaPaginado("categoria", 0, 20);
        verify(service).findByFormatoPaginado("formato", 0, 20);
        verify(service).findByAutorPaginado("autor", 0, 20);
        verify(service).findByPrecoPaginado(preco, 0, 20);
        verify(service).findByImagemUrlPaginado("imagem", 0, 20);
    }
}
