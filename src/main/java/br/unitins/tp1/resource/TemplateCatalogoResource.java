package br.unitins.tp1.resource;

import java.util.List;

import br.unitins.tp1.dto.TemplateBuscaDTO;
import br.unitins.tp1.dto.TemplateDetalheDTO;
import br.unitins.tp1.service.TemplateCatalogoService;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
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
public class TemplateCatalogoResource {

    @Inject
    TemplateCatalogoService service;

    @GET
    public List<TemplateBuscaDTO> buscar(@QueryParam("nome") String nome) {
        return service.buscar(nome);
    }

    @GET
    @Path("/{id}")
    public TemplateDetalheDTO buscarPorId(@PathParam("id") Long id) {
        return service.buscarPorId(id);
    }
}
