package br.unitins.tp1.resource;

import java.net.URI;
import java.util.List;

import br.unitins.tp1.dto.PrecificacaoDTO;
import br.unitins.tp1.model.Precificacao;
import br.unitins.tp1.service.PrecificacaoService;
import org.jboss.logging.Logger;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import jakarta.inject.Inject;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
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

@Path("/precificacoes")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("ADM")
@Tag(name = "Precificações", description = "Consulta e administração dos preços e promoções dos modelos.")
public class PrecificacaoResource {

    private static final Logger LOG = Logger.getLogger(PrecificacaoResource.class);

    @Inject PrecificacaoService service;
    @Context UriInfo uriInfo;

    @POST
    @Operation(summary = "Criar precificação", description = "Cadastra preço, moeda e dados de promoção.")
    public Response create(@Valid PrecificacaoDTO dto) {
        Precificacao precificacao = service.create(dto);
        URI location = uriInfo.getAbsolutePathBuilder().path(precificacao.getId().toString()).build();
        LOG.infof("Precificação criada; precificacaoId=%d", precificacao.getId());
        return Response.created(location).entity(precificacao).build();
    }

    @GET
    @RolesAllowed({"ADM", "CRIADOR"})
    @Operation(summary = "Listar precificações", description = "Retorna as opções de preço disponíveis para administradores e criadores.")
    public List<Precificacao> findAll() {
        List<Precificacao> precificacoes = service.findAll();
        LOG.debugf("Precificações consultadas; quantidade=%d", precificacoes.size());
        return precificacoes;
    }

    @GET
    @Path("/{id}")
    @Operation(summary = "Consultar precificação por ID", description = "Retorna a precificação indicada. Restrito a administradores.")
    public Precificacao findById(@PathParam("id") Long id) {
        LOG.debugf("Precificação consultada; precificacaoId=%d", id);
        return service.findById(id);
    }

    @PUT
    @Path("/{id}")
    @Operation(summary = "Atualizar precificação por ID", description = "Altera preço, moeda ou dados da promoção indicada.")
    public Precificacao update(@PathParam("id") Long id, @Valid PrecificacaoDTO dto) {
        Precificacao precificacao = service.update(id, dto);
        LOG.infof("Precificação atualizada; precificacaoId=%d", id);
        return precificacao;
    }

    @DELETE
    @Path("/{id}")
    @Operation(summary = "Excluir precificação por ID", description = "Remove a precificação indicada se não estiver vinculada a modelos.")
    public Response delete(@PathParam("id") Long id) {
        service.delete(id);
        LOG.infof("Precificação excluída; precificacaoId=%d", id);
        return Response.noContent().build();
    }
}