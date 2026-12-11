package br.unitins.tp1.resource;

import java.net.URI;
import java.util.List;

import br.unitins.tp1.dto.FormatoDTO;
import br.unitins.tp1.model.Formato;
import br.unitins.tp1.service.FormatoService;
import org.jboss.logging.Logger;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import jakarta.inject.Inject;
import jakarta.annotation.security.PermitAll;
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

@Path("/formatos")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("ADM")
@Tag(name = "Formatos", description = "Consulta e administração dos formatos de arquivo dos modelos.")
public class FormatoResource {

    private static final Logger LOG = Logger.getLogger(FormatoResource.class);

    @Inject FormatoService service;
    @Context UriInfo uriInfo;

    @POST
    @Operation(summary = "Criar formato", description = "Cadastra um formato e sua extensão.")
    public Response create(@Valid FormatoDTO dto) {
        Formato formato = service.create(dto);
        URI location = uriInfo.getAbsolutePathBuilder().path(formato.getId().toString()).build();
        LOG.infof("Formato criado; formatoId=%d", formato.getId());
        return Response.created(location).entity(formato).build();
    }

    @GET
    @PermitAll
    @Operation(summary = "Listar formatos", description = "Retorna os formatos disponíveis para modelos.")
    public List<Formato> findAll() {
        List<Formato> formatos = service.findAll();
        LOG.debugf("Formatos consultados; quantidade=%d", formatos.size());
        return formatos;
    }

    @GET
    @PermitAll
    @Path("/{id}")
    @Operation(summary = "Consultar formato por ID", description = "Retorna o formato indicado.")
    public Formato findById(@PathParam("id") Long id) {
        LOG.debugf("Formato consultado; formatoId=%d", id);
        return service.findById(id);
    }

    @GET
    @PermitAll
    @Path("/search/{nome}")
    @Operation(summary = "Buscar formato por nome", description = "Pesquisa formatos pelo nome.")
    public List<Formato> findByNome(@PathParam("nome") String nome) {
        List<Formato> formatos = service.findByNome(nome);
        LOG.debugf("Formatos pesquisados; quantidade=%d", formatos.size());
        return formatos;
    }

    @PUT
    @Path("/{id}")
    @Operation(summary = "Atualizar formato por ID", description = "Altera o nome ou a extensão do formato indicado.")
    public Formato update(@PathParam("id") Long id, @Valid FormatoDTO dto) {
        Formato formato = service.update(id, dto);
        LOG.infof("Formato atualizado; formatoId=%d", id);
        return formato;
    }

    @DELETE
    @Path("/{id}")
    @Operation(summary = "Excluir formato por ID", description = "Remove o formato indicado se não estiver vinculado a modelos.")
    public Response delete(@PathParam("id") Long id) {
        service.delete(id);
        LOG.infof("Formato excluído; formatoId=%d", id);
        return Response.noContent().build();
    }
}