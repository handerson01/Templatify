package br.unitins.tp1.resource;

import java.net.URI;
import java.util.List;

import br.unitins.tp1.dto.PaginaResponseDTO;
import br.unitins.tp1.dto.PaginacaoQueryDTO;
import br.unitins.tp1.dto.TemplateNuvemDTO;
import br.unitins.tp1.dto.TemplateNuvemResponseDTO;
import br.unitins.tp1.service.TemplateNuvemService;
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
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

@Path("/templates-nuvem")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed({"ADM", "CRIADOR"})
@Tag(name = "Modelos na nuvem", description = "Gerenciamento de modelos disponibilizados por plataformas de nuvem.")
public class TemplateNuvemResource {

    private static final Logger LOG = Logger.getLogger(TemplateNuvemResource.class);

    @Inject TemplateNuvemService service;
    @Context UriInfo uriInfo;

    @POST
    @Operation(summary = "Cadastrar modelo na nuvem", description = "Cadastra um modelo com URL de acesso e plataforma.")
    public Response create(@Valid TemplateNuvemDTO dto) {
        TemplateNuvemResponseDTO created = service.create(dto);
        URI location = uriInfo.getAbsolutePathBuilder().path(created.id().toString()).build();
        LOG.infof("Template na nuvem criado; templateId=%d", created.id());
        return Response.created(location).entity(created).build();
    }

    @GET
    @Operation(summary = "Listar modelos na nuvem", description = "Lista, de forma paginada, os modelos na nuvem acessíveis ao usuário.")
    public PaginaResponseDTO<TemplateNuvemResponseDTO> findAll(
            @BeanParam @Valid PaginacaoQueryDTO paginacao) {
        PaginaResponseDTO<TemplateNuvemResponseDTO> templates =
                service.findAllPaginado(paginacao.pagina(), paginacao.tamanho());
        LOG.debugf("Templates na nuvem consultados; quantidade=%d", templates.conteudo().size());
        return templates;
    }

    @GET
    @Path("/{id}")
    @Operation(summary = "Consultar modelo na nuvem por ID", description = "Retorna os dados do modelo indicado se estiver acessível.")
    public TemplateNuvemResponseDTO findById(@PathParam("id") Long id) {
        LOG.debugf("Template na nuvem consultado; templateId=%d", id);
        return service.findById(id);
    }

    @GET
    @Path("/search/nome/{nome}")
    @Operation(summary = "Pesquisar modelos na nuvem por nome", description = "Pesquisa modelos pelo nome, com paginação.")
    public PaginaResponseDTO<TemplateNuvemResponseDTO> findByNome(
            @PathParam("nome") String nome,
            @BeanParam @Valid PaginacaoQueryDTO paginacao) {
        PaginaResponseDTO<TemplateNuvemResponseDTO> templates =
                service.findByNomePaginado(nome, paginacao.pagina(), paginacao.tamanho());
        LOG.debugf("Templates na nuvem pesquisados; quantidade=%d", templates.conteudo().size());
        return templates;
    }

    @PUT
    @Path("/{id}")
    @Operation(summary = "Atualizar modelo na nuvem por ID", description = "Substitui os dados do modelo indicado se estiver acessível.")
    public TemplateNuvemResponseDTO update(@PathParam("id") Long id, @Valid TemplateNuvemDTO dto) {
        TemplateNuvemResponseDTO template = service.update(id, dto);
        LOG.infof("Template na nuvem atualizado; templateId=%d", id);
        return template;
    }

    @DELETE
    @Path("/{id}")
    @Operation(summary = "Excluir modelo na nuvem por ID", description = "Remove o modelo indicado se ainda não tiver sido comprado.")
    public Response delete(@PathParam("id") Long id) {
        service.delete(id);
        LOG.infof("Template na nuvem excluído; templateId=%d", id);
        return Response.noContent().build();
    }
}