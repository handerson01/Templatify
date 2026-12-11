package br.unitins.tp1.resource;

import java.util.List;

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
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/clientes/{clienteId}/enderecos")
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("ADM")
@Tag(name = "Endereços", description = "Consulta administrativa de endereços de clientes.")
public class ClienteEnderecoResource {

    private static final Logger LOG = Logger.getLogger(ClienteEnderecoResource.class);

    @Inject
    EnderecoService service;

    @GET
    @Operation(summary = "Listar endereços do cliente", description = "Lista, de forma paginada, os endereços do cliente informado pelo administrador.")
    public PaginaResponseDTO<EnderecoResponseDTO> listar(
            @PathParam("clienteId") Long clienteId,
            @BeanParam @Valid PaginacaoQueryDTO paginacao) {
        PaginaResponseDTO<EnderecoResponseDTO> enderecos =
                service.listarDoClienteParaAdmPaginado(
                        clienteId, paginacao.pagina(), paginacao.tamanho());
        LOG.debugf("Endereços de cliente listados pelo administrador; clienteId=%d; quantidade=%d",
                new Object[] { clienteId, enderecos.conteudo().size() });
        return enderecos;
    }
}
