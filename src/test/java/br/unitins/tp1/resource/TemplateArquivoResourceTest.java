package br.unitins.tp1.resource;

import java.net.URI;
import java.math.BigDecimal;
import java.util.List;

import br.unitins.tp1.dto.PaginaResponseDTO;
import br.unitins.tp1.dto.PaginacaoQueryDTO;
import br.unitins.tp1.dto.TemplateArquivoDTO;
import br.unitins.tp1.dto.TemplateArquivoResponseDTO;
import br.unitins.tp1.service.TemplateArquivoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;
import jakarta.ws.rs.core.UriInfo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TemplateArquivoResourceTest {

    @Mock
    TemplateArquivoService service;

    @Mock
    UriInfo uriInfo;

    @Mock
    UriBuilder uriBuilder;

    @InjectMocks
    TemplateArquivoResource resource;

    @Test
    void findAllFindByIdAndFindByNomeReturnOkWithServiceResults() {
        TemplateArquivoResponseDTO template = new TemplateArquivoResponseDTO(
                7L, "Template", "Descrição", 1L, 2L, 3L, 4L,
                true, "https://example.com/template.zip", 1_024_000L,
                new BigDecimal("1.02"));
        List<TemplateArquivoResponseDTO> templates = List.of(template);
        PaginaResponseDTO<TemplateArquivoResponseDTO> pagina =
                PaginaResponseDTO.de(templates, 0, 20, templates.size());
        when(service.findAllPaginado(0, 20)).thenReturn(pagina);
        when(service.findById(7L)).thenReturn(template);
        when(service.findByNomePaginado("Template", 0, 20)).thenReturn(pagina);
        PaginacaoQueryDTO paginacao = new PaginacaoQueryDTO();

        Response allResponse = resource.findAll(paginacao);
        Response idResponse = resource.findById(7L);
        Response nameResponse = resource.findByNome("Template", paginacao);

        assertEquals(Response.Status.OK.getStatusCode(), allResponse.getStatus());
        assertSame(pagina, allResponse.getEntity());
        assertEquals(Response.Status.OK.getStatusCode(), idResponse.getStatus());
        assertSame(template, idResponse.getEntity());
        assertEquals(Response.Status.OK.getStatusCode(), nameResponse.getStatus());
        assertSame(pagina, nameResponse.getEntity());
        verify(service).findAllPaginado(0, 20);
        verify(service).findById(7L);
        verify(service).findByNomePaginado("Template", 0, 20);
    }

    @Test
    void createRetornaCreatedEUpdateRetornaOk() {
        TemplateArquivoDTO dto = org.mockito.Mockito.mock(TemplateArquivoDTO.class);
        TemplateArquivoResponseDTO template = new TemplateArquivoResponseDTO(
                7L, "Template", "Descrição", 1L, 2L, 3L, 4L,
                true, "https://example.com/template.zip", 1_024_000L,
                new BigDecimal("1.02"));
        URI location = URI.create("http://localhost/templates-arquivo/7");
        when(service.create(dto)).thenReturn(template);
        when(service.update(7L, dto)).thenReturn(template);
        when(uriInfo.getAbsolutePathBuilder()).thenReturn(uriBuilder);
        when(uriBuilder.path("7")).thenReturn(uriBuilder);
        when(uriBuilder.build()).thenReturn(location);

        Response createResponse = resource.create(dto);
        Response updateResponse = resource.update(7L, dto);

        assertEquals(Response.Status.CREATED.getStatusCode(), createResponse.getStatus());
        assertEquals(location, createResponse.getLocation());
        assertSame(template, createResponse.getEntity());
        assertEquals(Response.Status.OK.getStatusCode(), updateResponse.getStatus());
        assertSame(template, updateResponse.getEntity());
        verify(service).create(dto);
        verify(service).update(7L, dto);
    }

    @Test
    void respostaNaoIncluiChecksum() {
        TemplateArquivoResponseDTO template = new TemplateArquivoResponseDTO(
                7L, "Template", "Descrição", 1L, 2L, 3L, 4L,
                true, "https://example.com/template.zip", 1_024_000L,
                new BigDecimal("1.02"));

        assertFalse(new ObjectMapper().valueToTree(template).has("checksum"));
    }

    @Test
    void deleteRetornaNoContent() {
        Response response = resource.delete(7L);

        assertEquals(Response.Status.NO_CONTENT.getStatusCode(), response.getStatus());
        verify(service).delete(7L);
    }
}
