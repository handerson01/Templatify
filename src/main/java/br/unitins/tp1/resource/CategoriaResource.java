package br.unitins.tp1.resource;

import java.net.URI;
import java.util.List;

import br.unitins.tp1.dto.CategoriaDTO;
import br.unitins.tp1.model.Categoria;
import br.unitins.tp1.service.CategoriaService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.UriInfo;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import io.quarkus.security.identity.SecurityIdentity;
import org.jboss.logging.Logger;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("/categorias")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed("ADM")
@Tag(name = "Categorias", description = "Consulta e administração das categorias de modelos.")
public class CategoriaResource {

    private static final Logger LOG = Logger.getLogger(CategoriaResource.class);

    @Inject
    CategoriaService service;

    @Inject
    SecurityIdentity identity;

    @Context
    UriInfo uriInfo;

    @POST
    @Operation(summary = "Criar categoria", description = "Cadastra uma categoria para organizar os modelos.")
    public Response criar(CategoriaDTO dto) {
        Categoria categoria = service.salvar(dto);
        URI location = uriInfo.getAbsolutePathBuilder().path(categoria.getId().toString()).build();
        LOG.infof("Categoria criada; categoriaId=%d", categoria.getId());
        return Response.created(location).entity(categoria).build();
    }

    @GET
    @PermitAll
    @Operation(
            summary = "Listar categorias",
            description = "Visitantes e criadores recebem somente categorias ativas. O administrador pode consultar todas.")
    public List<Categoria> listarTodos() {
        List<Categoria> categorias = service.listarTodos();
        List<Categoria> visiveis = identity.hasRole("ADM")
                ? categorias
                : categorias.stream().filter(categoria -> Boolean.TRUE.equals(categoria.getAtiva())).toList();
        LOG.debugf("Categorias consultadas; quantidade=%d", visiveis.size());
        return visiveis;
    }

    @GET
    @PermitAll
    @Path("/{id}")
    @Operation(
            summary = "Consultar categoria por ID",
            description = "Retorna uma categoria pelo identificador. Categorias inativas só são visíveis ao administrador.")
    public Categoria buscarPorId(@PathParam("id") Long id) {
        Categoria categoria = service.buscarPorId(id);
        if (!identity.hasRole("ADM") && !Boolean.TRUE.equals(categoria.getAtiva())) {
            throw new jakarta.ws.rs.NotFoundException("Categoria não encontrada.");
        }
        LOG.debugf("Categoria consultada; categoriaId=%d", id);
        return categoria;
    }

    @PUT
    @Path("/{id}")
    @Operation(summary = "Atualizar categoria por ID", description = "Altera os dados e a situação da categoria indicada.")
    public Categoria atualizar(@PathParam("id") Long id, CategoriaDTO dto) {
        Categoria categoria = service.atualizar(id, dto);
        LOG.infof("Categoria atualizada; categoriaId=%d", id);
        return categoria;
    }

    @PUT
    @Path("/{id}/inativar")
    @Operation(summary = "Inativar categoria por ID", description = "Oculta a categoria indicada das consultas públicas e impede novos vínculos.")
    public Categoria inativar(@PathParam("id") Long id) {
        Categoria categoria = service.inativar(id);
        LOG.infof("Categoria inativada; categoriaId=%d", id);
        return categoria;
    }

    @DELETE
    @Path("/{id}")
    @Operation(summary = "Excluir categoria por ID", description = "Remove a categoria indicada se não estiver vinculada a modelos.")
    public Response deletar(@PathParam("id") Long id) {
        service.deletar(id);
        LOG.infof("Categoria excluída; categoriaId=%d", id);
        return Response.noContent().build();
    }
}