package br.unitins.tp1.resource;

import java.util.List;

import br.unitins.tp1.dto.ListaDesejoItemResponseDTO;
import br.unitins.tp1.dto.PaginaResponseDTO;
import br.unitins.tp1.dto.PaginacaoQueryDTO;
import br.unitins.tp1.service.ListaDesejoService;
import org.jboss.logging.Logger;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/lista-desejos")
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("CLIENTE")
@Tag(name = "Lista de desejos", description = "Gerenciamento da lista de desejos do cliente autenticado.")
public class ListaDesejoResource {

    private static final Logger LOG = Logger.getLogger(ListaDesejoResource.class);

    @Inject
    ListaDesejoService service;

    @GET
    @Operation(summary = "Consultar lista de desejos", description = "Retorna, de forma paginada, os modelos salvos pelo cliente autenticado.")
    public PaginaResponseDTO<ListaDesejoItemResponseDTO> listar(
            @BeanParam @Valid PaginacaoQueryDTO paginacao) {
        PaginaResponseDTO<ListaDesejoItemResponseDTO> itens =
                service.listarDoClienteAutenticadoPaginado(
                        paginacao.pagina(), paginacao.tamanho());
        LOG.debugf("Lista de desejos consultada; quantidade=%d", itens.conteudo().size());
        return itens;
    }

    @PUT
    @Path("/{templateId}")
    @Operation(summary = "Adicionar modelo à lista de desejos", description = "Adiciona um modelo ativo à lista do cliente.")
    public Response adicionar(@PathParam("templateId") Long templateId) {
        service.adicionarTemplate(templateId);
        LOG.infof("Template adicionado à lista de desejos; templateId=%d", templateId);
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{templateId}")
    @Operation(summary = "Remover modelo da lista de desejos", description = "Remove um modelo da lista do cliente autenticado.")
    public Response remover(@PathParam("templateId") Long templateId) {
        service.removerTemplate(templateId);
        LOG.infof("Template removido da lista de desejos; templateId=%d", templateId);
        return Response.noContent().build();
    }
}
