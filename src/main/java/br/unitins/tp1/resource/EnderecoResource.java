package br.unitins.tp1.resource;

import java.net.URI;
import java.util.List;

import br.unitins.tp1.dto.EnderecoDTO;
import br.unitins.tp1.dto.EnderecoResponseDTO;
import br.unitins.tp1.dto.PaginaResponseDTO;
import br.unitins.tp1.dto.PaginacaoQueryDTO;
import br.unitins.tp1.service.EnderecoService;
import org.jboss.logging.Logger;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.DELETE;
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

@Path("/enderecos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Endereços", description = "Cadastro e consulta de endereços vinculados a clientes.")
public class EnderecoResource {

    private static final Logger LOG = Logger.getLogger(EnderecoResource.class);

    @Inject
    EnderecoService service;

    @Context
    UriInfo uriInfo;

    @GET
    @RolesAllowed({"ADM", "CLIENTE"})
    @Operation(summary = "Listar endereços acessíveis", description = "Cliente consulta os próprios endereços; administrador consulta os endereços de clientes ativos.")
    public PaginaResponseDTO<EnderecoResponseDTO> listar(
            @BeanParam @Valid PaginacaoQueryDTO paginacao) {
        PaginaResponseDTO<EnderecoResponseDTO> enderecos =
                service.listarAcessiveisPaginado(
                        paginacao.pagina(), paginacao.tamanho());
        LOG.debugf("Endereços acessíveis consultados; quantidade=%d", enderecos.conteudo().size());
        return enderecos;
    }

    @GET
    @Path("/{id}")
    @RolesAllowed({"ADM", "CLIENTE"})
    @Operation(summary = "Consultar endereço por ID", description = "Retorna um endereço próprio ou, para ADM, de um cliente ativo.")
    public EnderecoResponseDTO buscarPorId(@PathParam("id") Long id) {
        LOG.debugf("Endereço consultado; enderecoId=%d", id);
        return service.buscarAcessivel(id);
    }

    @POST
    @RolesAllowed("CLIENTE")
    @Operation(summary = "Cadastrar endereço", description = "Cadastra um endereço para o cliente identificado pelo token.")
    public Response criar(@Valid EnderecoDTO dto) {
        EnderecoResponseDTO criado = service.criar(dto);
        URI location = uriInfo.getAbsolutePathBuilder().path(criado.id().toString()).build();
        LOG.infof("Endereço criado; enderecoId=%d", criado.id());
        return Response.created(location).entity(criado).build();
    }

    @DELETE
    @Path("/{id}")
    @RolesAllowed("CLIENTE")
    @Operation(summary = "Excluir endereço por ID", description = "Remove o endereço indicado se pertencer ao cliente autenticado.")
    public Response deletar(@PathParam("id") Long id) {
        service.deletarDoClienteAutenticado(id);
        LOG.infof("Endereço excluído pelo proprietário; enderecoId=%d", id);
        return Response.noContent().build();
    }
}
