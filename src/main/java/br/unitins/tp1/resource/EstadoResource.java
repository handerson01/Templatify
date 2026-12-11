package br.unitins.tp1.resource;

import java.util.List;

import br.unitins.tp1.dto.EstadoResponseDTO;
import br.unitins.tp1.service.EstadoService;
import org.jboss.logging.Logger;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/estados")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Localidades", description = "Consulta de estados e municípios brasileiros.")
public class EstadoResource {

    private static final Logger LOG = Logger.getLogger(EstadoResource.class);

    @Inject
    EstadoService service;

    @GET
    @PermitAll
    @Operation(summary = "Listar estados", description = "Retorna a lista de estados brasileiros.")
    public List<EstadoResponseDTO> listar() {
        List<EstadoResponseDTO> estados = service.listar().stream()
                .map(EstadoResponseDTO::fromEntity)
                .toList();
        LOG.debugf("Estados consultados; quantidade=%d", estados.size());
        return estados;
    }
}
