package br.unitins.tp1.resource;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.unitins.tp1.dto.TemplateBuscaDTO;
import br.unitins.tp1.dto.TemplateDetalheDTO;
import br.unitins.tp1.dto.PaginaResponseDTO;
import br.unitins.tp1.dto.PaginacaoQueryDTO;
import br.unitins.tp1.service.TemplateCatalogoService;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TemplateCatalogoResourceTest {

    @Mock
    TemplateCatalogoService service;

    @InjectMocks
    TemplateCatalogoResource resource;

    @Test
    void buscaEncaminhaNomeAoService() {
        List<TemplateBuscaDTO> templates = List.of();
        PaginaResponseDTO<TemplateBuscaDTO> pagina =
                PaginaResponseDTO.de(templates, 0, 20, 0);
        when(service.buscarPaginado("template", 0, 20)).thenReturn(pagina);

        assertSame(pagina, resource.buscar("template", new PaginacaoQueryDTO()));

        verify(service).buscarPaginado("template", 0, 20);
    }

    @Test
    void buscaPorIdEncaminhaAoService() {
        TemplateDetalheDTO template = new TemplateDetalheDTO(
                41L, "NUVEM", "Template cloud", "Descrição", "Categoria", "Autor", "Formato",
                null, "BRL", null, null, null, List.of(), "Canva", true, null, null);
        when(service.buscarPorId(41L)).thenReturn(template);

        assertSame(template, resource.buscarPorId(41L));

        verify(service).buscarPorId(41L);
    }
}
