package br.unitins.tp1.resource;

import br.unitins.tp1.dto.ImagemDTO;
import br.unitins.tp1.dto.ImagemResponseDTO;
import br.unitins.tp1.dto.PaginaResponseDTO;
import br.unitins.tp1.dto.PaginacaoQueryDTO;
import br.unitins.tp1.service.ImagemService;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;
import jakarta.ws.rs.core.UriInfo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.net.URI;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ImagemResourceTest {

    @Mock
    ImagemService service;

    @Mock
    UriInfo uriInfo;

    @Mock
    UriBuilder uriBuilder;

    @InjectMocks
    ImagemResource resource;

    @Test
    void createRetornaCreatedComImagemCriada() {
        ImagemDTO dto = new ImagemDTO("https://example.com/image.png", "Capa", 12L);
        ImagemResponseDTO imagem = new ImagemResponseDTO(
                5L, "https://example.com/image.png", "Capa", 12L);
        URI location = URI.create("http://localhost/imagens/5");
        when(service.create(dto)).thenReturn(imagem);
        when(uriInfo.getAbsolutePathBuilder()).thenReturn(uriBuilder);
        when(uriBuilder.path("5")).thenReturn(uriBuilder);
        when(uriBuilder.build()).thenReturn(location);

        Response response = resource.create(dto);

        assertEquals(Response.Status.CREATED.getStatusCode(), response.getStatus());
        assertEquals(location, response.getLocation());
        assertSame(imagem, response.getEntity());
        verify(service).create(dto);
    }

    @Test
    void consultasEUpdateDelegamAoService() {
        ImagemDTO dto = new ImagemDTO("https://example.com/image.png", "Capa", 12L);
        ImagemResponseDTO imagem = new ImagemResponseDTO(
                5L, "https://example.com/image.png", "Capa", 12L);
        List<ImagemResponseDTO> imagens = List.of(imagem);
        PaginaResponseDTO<ImagemResponseDTO> pagina =
                PaginaResponseDTO.de(imagens, 0, 20, imagens.size());
        when(service.findAllPaginado(0, 20)).thenReturn(pagina);
        when(service.findById(5L)).thenReturn(imagem);
        when(service.findByTemplatePaginado(12L, 0, 20)).thenReturn(pagina);
        when(service.update(5L, dto)).thenReturn(imagem);
        PaginacaoQueryDTO paginacao = new PaginacaoQueryDTO();

        assertSame(pagina, resource.findAll(paginacao));
        assertSame(imagem, resource.findById(5L));
        assertSame(pagina, resource.findByTemplate(12L, paginacao));
        assertSame(imagem, resource.update(5L, dto));

        verify(service).findAllPaginado(0, 20);
        verify(service).findById(5L);
        verify(service).findByTemplatePaginado(12L, 0, 20);
        verify(service).update(5L, dto);
    }

    @Test
    void deleteRetornaNoContent() {
        Response response = resource.delete(5L);

        assertEquals(Response.Status.NO_CONTENT.getStatusCode(), response.getStatus());
        verify(service).delete(5L);
    }
}
