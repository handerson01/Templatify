package br.unitins.tp1.resource;

import java.util.List;

import br.unitins.tp1.dto.PaginaResponseDTO;
import br.unitins.tp1.dto.PaginacaoQueryDTO;
import br.unitins.tp1.dto.MunicipioResponseDTO;
import br.unitins.tp1.service.MunicipioService;
import org.jboss.logging.Logger;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

@Path("/municipios")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Localidades", description = "Consulta de estados e municípios brasileiros.")
public class MunicipioResource {

    private static final Logger LOG = Logger.getLogger(MunicipioResource.class);

    @Inject
    MunicipioService service;

    @GET
    @PermitAll
    @Operation(
            summary = "Listar municípios de um estado",
            description = "Informe estadoId. A resposta é paginada; page começa em zero e size aceita de 1 a 100.")
    public PaginaResponseDTO<MunicipioResponseDTO> listarPorEstado(
            @QueryParam("estadoId") Long estadoId,
            @BeanParam @Valid PaginacaoQueryDTO paginacao) {
        PaginaResponseDTO<MunicipioResponseDTO> municipios =
                service.listarPorEstadoPaginado(
                                estadoId, paginacao.pagina(), paginacao.tamanho())
                        .mapear(MunicipioResponseDTO::fromEntity);
        LOG.debugf("Municípios consultados; estadoId=%d; quantidade=%d",
                new Object[] { estadoId, municipios.conteudo().size() });
        return municipios;
    }
}
