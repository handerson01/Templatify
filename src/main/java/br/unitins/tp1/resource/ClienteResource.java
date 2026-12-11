package br.unitins.tp1.resource;

import java.util.List;

import br.unitins.tp1.dto.ClienteResponseDTO;
import br.unitins.tp1.dto.PaginaResponseDTO;
import br.unitins.tp1.dto.PaginacaoQueryDTO;
import br.unitins.tp1.service.UsuarioService;
import org.jboss.logging.Logger;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/clientes")
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("ADM")
@Tag(name = "Clientes", description = "Consulta administrativa das contas com perfil de cliente.")
public class ClienteResource {

    private static final Logger LOG = Logger.getLogger(ClienteResource.class);

    @Inject
    UsuarioService usuarioService;

    @GET
    @Operation(summary = "Listar clientes", description = "Lista as contas com perfil CLIENTE, sem expor senhas.")
    public PaginaResponseDTO<ClienteResponseDTO> listar(
            @BeanParam @Valid PaginacaoQueryDTO paginacao) {
        PaginaResponseDTO<ClienteResponseDTO> clientes =
                usuarioService.listarClientesPaginado(
                                paginacao.pagina(), paginacao.tamanho())
                        .mapear(ClienteResponseDTO::fromEntity);
        LOG.debugf("Clientes listados pelo administrador; quantidade=%d", clientes.conteudo().size());
        return clientes;
    }
}
