package br.unitins.tp1.resource;

import br.unitins.tp1.dto.CompraAdministrativaResponseDTO;
import br.unitins.tp1.dto.PaginaResponseDTO;
import br.unitins.tp1.dto.PaginacaoQueryDTO;
import br.unitins.tp1.service.CompraService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.jboss.logging.Logger;

@Path("/administracao/compras")
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("ADM")
@Tag(name = "Administração de compras", description = "Consulta administrativa do histórico geral de compras.")
public class AdministracaoCompraResource {

    private static final Logger LOG = Logger.getLogger(AdministracaoCompraResource.class);

    @Inject
    CompraService compraService;

    @GET
    @Operation(
            summary = "Listar todas as compras",
            description = "Retorna, de forma paginada, as compras de todos os clientes, incluindo o identificador e o login do comprador.")
    public PaginaResponseDTO<CompraAdministrativaResponseDTO> listarTodas(
            @BeanParam @Valid PaginacaoQueryDTO paginacao) {
        PaginaResponseDTO<CompraAdministrativaResponseDTO> compras =
                compraService.listarTodasParaAdministradorPaginado(
                        paginacao.pagina(), paginacao.tamanho());
        LOG.debugf("Todas as compras consultadas pelo administrador; quantidade=%d",
                compras.conteudo().size());
        return compras;
    }
}
