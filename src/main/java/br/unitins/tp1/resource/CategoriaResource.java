package br.unitins.tp1.resource;

import br.unitins.tp1.dto.CategoriaDTO;
import br.unitins.tp1.model.Categoria;
import br.unitins.tp1.service.CategoriaService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import io.quarkus.security.identity.SecurityIdentity;

import java.util.List;

@Path("/categorias")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed("ADM")
public class CategoriaResource {

    @Inject
    CategoriaService service;

    @Inject
    SecurityIdentity identity;

    @POST
    public Response criar(CategoriaDTO dto) {
        Categoria categoria = service.salvar(dto);
        return Response.status(Response.Status.CREATED).entity(categoria).build();
    }

    @GET
    @PermitAll
    public List<Categoria> listarTodos() {
        List<Categoria> categorias = service.listarTodos();
        if (identity.hasRole("ADM")) return categorias;
        return categorias.stream().filter(categoria -> Boolean.TRUE.equals(categoria.getAtiva())).toList();
    }

    @GET
    @PermitAll
    @Path("/{id}")
    public Categoria buscarPorId(@PathParam("id") Long id) {
        Categoria categoria = service.buscarPorId(id);
        if (!identity.hasRole("ADM") && !Boolean.TRUE.equals(categoria.getAtiva())) {
            throw new jakarta.ws.rs.NotFoundException("Categoria não encontrada.");
        }
        return categoria;
    }

    @PUT
    @Path("/{id}")
    public Categoria atualizar(@PathParam("id") Long id, CategoriaDTO dto) {
        return service.atualizar(id, dto);
    }

    @PUT
    @Path("/{id}/inativar")
    public Categoria inativar(@PathParam("id") Long id) {
        return service.inativar(id);
    }

    @DELETE
    @Path("/{id}")
    public Response deletar(@PathParam("id") Long id) {
        service.deletar(id);
        return Response.noContent().build();
    }
}