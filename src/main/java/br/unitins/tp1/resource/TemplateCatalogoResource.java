package br.unitins.tp1.resource;

import java.util.List;

import br.unitins.tp1.dto.PaginaResponseDTO;
import br.unitins.tp1.dto.PaginacaoQueryDTO;
import br.unitins.tp1.dto.TemplateBuscaDTO;
import br.unitins.tp1.dto.TemplateDetalheDTO;
import br.unitins.tp1.service.TemplateCatalogoService;
import org.jboss.logging.Logger;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

@Path("/catalogo/templates")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@PermitAll
@Tag(name = "Catálogo", description = "Consulta pública dos modelos ativos disponíveis na vitrine.")
public class TemplateCatalogoResource {

    private static final Logger LOG = Logger.getLogger(TemplateCatalogoResource.class);

    @Inject
    TemplateCatalogoService service;

    @GET
    @Operation(summary = "Pesquisar modelos do catálogo", description = "Lista modelos ativos. Pode filtrar por nome e definir página e tamanho.")
    public PaginaResponseDTO<TemplateBuscaDTO> buscar(
            @QueryParam("nome") String nome,
            @BeanParam @Valid PaginacaoQueryDTO paginacao) {
        PaginaResponseDTO<TemplateBuscaDTO> templates =
                service.buscarPaginado(nome, paginacao.pagina(), paginacao.tamanho());
        LOG.debugf("Catálogo público consultado; quantidade=%d", templates.conteudo().size());
        return templates;
    }

    @GET
    @Path("/{id}")
    @Operation(summary = "Consultar modelo por ID", description = "Retorna os dados públicos do modelo ativo indicado.")
    public TemplateDetalheDTO buscarPorId(@PathParam("id") Long id) {
        LOG.debugf("Detalhe público consultado; templateId=%d", id);
        return service.buscarPorId(id);
    }
}
