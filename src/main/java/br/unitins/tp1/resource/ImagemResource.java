package br.unitins.tp1.resource;

import java.net.URI;
import java.util.List;

import br.unitins.tp1.dto.PaginaResponseDTO;
import br.unitins.tp1.dto.PaginacaoQueryDTO;
import br.unitins.tp1.dto.ImagemDTO;
import br.unitins.tp1.dto.ImagemResponseDTO;
import br.unitins.tp1.service.ImagemService;
import org.jboss.logging.Logger;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import jakarta.inject.Inject;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.UriInfo;

@Path("/imagens")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed({"ADM", "CRIADOR"})
@Tag(name = "Imagens", description = "Cadastro e consulta de imagens dos modelos; criadores acessam apenas as próprias.")
public class ImagemResource {

    private static final Logger LOG = Logger.getLogger(ImagemResource.class);

    @Inject ImagemService service;
    @Context UriInfo uriInfo;

    @POST
    @Operation(summary = "Cadastrar imagem", description = "Vincula uma imagem a um modelo acessível ao usuário.")
    public Response create(@Valid ImagemDTO dto) {
        ImagemResponseDTO imagem = service.create(dto);
        URI location = uriInfo.getAbsolutePathBuilder().path(imagem.id().toString()).build();
        LOG.infof("Imagem criada; imagemId=%d", imagem.id());
        return Response.created(location).entity(imagem).build();
    }

    @GET
    @Operation(summary = "Listar imagens", description = "Lista, de forma paginada, as imagens acessíveis ao usuário.")
    public PaginaResponseDTO<ImagemResponseDTO> findAll(
            @BeanParam @Valid PaginacaoQueryDTO paginacao) {
        PaginaResponseDTO<ImagemResponseDTO> imagens =
                service.findAllPaginado(paginacao.pagina(), paginacao.tamanho());
        LOG.debugf("Imagens consultadas; quantidade=%d", imagens.conteudo().size());
        return imagens;
    }

    @GET
    @Path("/{id}")
    @Operation(summary = "Consultar imagem por ID", description = "Retorna a imagem indicada se estiver acessível ao usuário.")
    public ImagemResponseDTO findById(@PathParam("id") Long id) {
        LOG.debugf("Imagem consultada; imagemId=%d", id);
        return service.findById(id);
    }

    @GET
    @Path("/por-template/{idTemplate}")
    @Operation(summary = "Listar imagens por ID do modelo", description = "Lista, de forma paginada, as imagens vinculadas ao modelo indicado.")
    public PaginaResponseDTO<ImagemResponseDTO> findByTemplate(
            @PathParam("idTemplate") Long idTemplate,
            @BeanParam @Valid PaginacaoQueryDTO paginacao) {
        PaginaResponseDTO<ImagemResponseDTO> imagens =
                service.findByTemplatePaginado(
                        idTemplate, paginacao.pagina(), paginacao.tamanho());
        LOG.debugf("Imagens por template consultadas; templateId=%d; quantidade=%d",
                new Object[] { idTemplate, imagens.conteudo().size() });
        return imagens;
    }

    @PUT
    @Path("/{id}")
    @Operation(summary = "Atualizar imagem por ID", description = "Altera os dados ou o modelo associado à imagem indicada.")
    public ImagemResponseDTO update(@PathParam("id") Long id, @Valid ImagemDTO dto) {
        ImagemResponseDTO imagem = service.update(id, dto);
        LOG.infof("Imagem atualizada; imagemId=%d", id);
        return imagem;
    }

    @DELETE
    @Path("/{id}")
    @Operation(summary = "Excluir imagem por ID", description = "Remove a imagem indicada se estiver acessível ao usuário.")
    public Response delete(@PathParam("id") Long id) {
        service.delete(id);
        LOG.infof("Imagem excluída; imagemId=%d", id);
        return Response.noContent().build();
    }
}