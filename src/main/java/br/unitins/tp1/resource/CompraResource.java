package br.unitins.tp1.resource;

import java.net.URI;
import java.util.List;

import br.unitins.tp1.dto.CompraDTO;
import br.unitins.tp1.dto.CompraResponseDTO;
import br.unitins.tp1.dto.PaginaResponseDTO;
import br.unitins.tp1.dto.PaginacaoQueryDTO;
import br.unitins.tp1.service.CompraService;
import org.jboss.logging.Logger;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

@Path("/compras")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed("CLIENTE")
@Tag(name = "Compras", description = "Registro e consulta do histórico de compras do cliente autenticado.")
public class CompraResource {

    private static final Logger LOG = Logger.getLogger(CompraResource.class);

    @Inject
    CompraService service;

    @Context
    UriInfo uriInfo;

    @POST
    @Operation(summary = "Registrar compra", description = "Compra modelos ativos usando os preços atuais. O cliente é identificado pelo token.")
    public Response comprar(@Valid CompraDTO dto) {
        CompraResponseDTO compra = service.comprar(dto);
        URI location = uriInfo.getAbsolutePathBuilder().path(compra.id().toString()).build();
        LOG.infof("Compra confirmada; compraId=%d; itens=%d",
                new Object[] { compra.id(), compra.itens().size() });
        return Response.created(location).entity(compra).build();
    }

    @GET
    @Operation(summary = "Consultar histórico de compras", description = "Lista, de forma paginada, as compras do cliente autenticado.")
    public PaginaResponseDTO<CompraResponseDTO> listarHistorico(
            @BeanParam @Valid PaginacaoQueryDTO paginacao) {
        PaginaResponseDTO<CompraResponseDTO> compras =
                service.listarHistoricoPaginado(paginacao.pagina(), paginacao.tamanho());
        LOG.debugf("Histórico de compras consultado; quantidade=%d", compras.conteudo().size());
        return compras;
    }

    @GET
    @Path("/{id}")
    @Operation(summary = "Consultar compra por ID", description = "Retorna a compra indicada se pertencer ao cliente autenticado.")
    public CompraResponseDTO buscarPorId(@PathParam("id") Long id) {
        LOG.debugf("Detalhe de compra consultado; compraId=%d", id);
        return service.buscarPorId(id);
    }
}
