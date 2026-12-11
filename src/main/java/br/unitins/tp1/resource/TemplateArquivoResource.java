package br.unitins.tp1.resource;

import java.net.URI;
import java.util.List;
import br.unitins.tp1.dto.PaginaResponseDTO;
import br.unitins.tp1.dto.PaginacaoQueryDTO;
import br.unitins.tp1.dto.TemplateArquivoDTO;
import br.unitins.tp1.dto.TemplateArquivoResponseDTO;
import br.unitins.tp1.service.TemplateArquivoService;
import org.jboss.logging.Logger;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import jakarta.inject.Inject;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.UriInfo;

@Path("/templates-arquivo")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed({"ADM", "CRIADOR"})
@Tag(name = "Modelos de arquivo", description = "Gerenciamento de modelos entregues como arquivos.")
public class TemplateArquivoResource {

    private static final Logger LOG = Logger.getLogger(TemplateArquivoResource.class);

    @Inject
    TemplateArquivoService service;

    @Context
    UriInfo uriInfo;

    @GET
    @Operation(summary = "Listar modelos de arquivo", description = "Lista, de forma paginada, os modelos de arquivo acessíveis ao usuário.")
    public Response findAll(@BeanParam @Valid PaginacaoQueryDTO paginacao) {
        PaginaResponseDTO<TemplateArquivoResponseDTO> lista =
                service.findAllPaginado(paginacao.pagina(), paginacao.tamanho());
        LOG.debugf("Templates de arquivo consultados; quantidade=%d", lista.conteudo().size());
        return Response.ok(lista).build();
    }

    @GET
    @Path("/{id}")
    @Operation(summary = "Consultar modelo de arquivo por ID", description = "Retorna os dados do modelo de arquivo indicado se estiver acessível.")
    public Response findById(@PathParam("id") Long id) {
        LOG.debugf("Template de arquivo consultado; templateId=%d", id);
        return Response.ok(service.findById(id)).build();
    }

    @GET
    @Path("/search/nome/{nome}")
    @Operation(summary = "Pesquisar modelos de arquivo por nome", description = "Pesquisa modelos de arquivo pelo nome, com paginação.")
    public Response findByNome(
            @PathParam("nome") String nome,
            @BeanParam @Valid PaginacaoQueryDTO paginacao) {
        PaginaResponseDTO<TemplateArquivoResponseDTO> lista =
                service.findByNomePaginado(nome, paginacao.pagina(), paginacao.tamanho());
        LOG.debugf("Templates de arquivo pesquisados; quantidade=%d", lista.conteudo().size());
        return Response.ok(lista).build();
    }

    @POST
    @Operation(summary = "Cadastrar modelo de arquivo", description = "Cadastra um modelo de arquivo usando os dados e a URL de entrega.")
    public Response create(@Valid TemplateArquivoDTO dto) {
        TemplateArquivoResponseDTO response = service.create(dto);
        URI location = uriInfo.getAbsolutePathBuilder().path(Long.toString(response.id())).build();
        LOG.infof("Template de arquivo criado; templateId=%d", response.id());
        return Response.created(location).entity(response).build();
    }

    @PUT
    @Path("/{id}")
    @Operation(summary = "Atualizar modelo de arquivo por ID", description = "Substitui os dados do modelo de arquivo indicado se estiver acessível.")
    public Response update(@PathParam("id") Long id, @Valid TemplateArquivoDTO dto) {
        TemplateArquivoResponseDTO response = service.update(id, dto);
        LOG.infof("Template de arquivo atualizado; templateId=%d", id);
        return Response.ok(response).build();
    }

    @DELETE
    @Path("/{id}")
    @Operation(summary = "Excluir modelo de arquivo por ID", description = "Remove o modelo de arquivo indicado se ainda não tiver sido comprado.")
    public Response delete(@PathParam("id") Long id) {
        service.delete(id);
        LOG.infof("Template de arquivo excluído; templateId=%d", id);
        return Response.noContent().build();
    }
}
