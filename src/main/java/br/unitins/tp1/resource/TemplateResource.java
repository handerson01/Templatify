package br.unitins.tp1.resource;


import java.math.BigDecimal;
import java.util.List;
import br.unitins.tp1.dto.PaginaResponseDTO;
import br.unitins.tp1.dto.PaginacaoQueryDTO;
import br.unitins.tp1.dto.TemplateResponseDTO;

import br.unitins.tp1.service.TemplateService;
import br.unitins.tp1.service.TemplateAccessService;
import org.jboss.logging.Logger;
import jakarta.annotation.security.RolesAllowed;
import org.eclipse.microprofile.openapi.annotations.Operation;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.core.MediaType;

@Path("/templates")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed({"ADM", "CRIADOR"})
public class TemplateResource {
    private static final Logger LOG = Logger.getLogger(TemplateResource.class);

    @Inject 
    TemplateService service;

    @Inject
    TemplateAccessService accessService;
    
    @GET 
    @Operation(hidden = true)
    public PaginaResponseDTO<TemplateResponseDTO> listar(
            @BeanParam @Valid PaginacaoQueryDTO paginacao) {
        PaginaResponseDTO<TemplateResponseDTO> templates =
                service.findAllPaginado(paginacao.pagina(), paginacao.tamanho());
        LOG.debugf("Templates de gestão consultados; quantidade=%d", templates.conteudo().size());
        return templates;
    }

    @GET 
    @Operation(hidden = true)
    @Path("/{id}")
    public TemplateResponseDTO buscarPorId(@PathParam("id") Long id) {
        TemplateResponseDTO template = service.findById(id);
        accessService.verificarAutor(template.idAutor());
        LOG.debugf("Template de gestão consultado; templateId=%d", id);
        return template;
    }

    @GET 
    @Operation(hidden = true)
    @Path ("/nome/{nome}")
    public PaginaResponseDTO<TemplateResponseDTO> buscarPornome(
            @PathParam("nome") String nome, @BeanParam @Valid PaginacaoQueryDTO paginacao){
        PaginaResponseDTO<TemplateResponseDTO> templates =
                service.findByNomePaginado(nome, paginacao.pagina(), paginacao.tamanho());
        LOG.debugf("Templates pesquisados por nome; quantidade=%d", templates.conteudo().size());
        return templates;
    }

    @GET 
    @Operation(hidden = true)
    @Path ("/descricao/{descricao}")
    public PaginaResponseDTO<TemplateResponseDTO> buscarPorDescricao(
            @PathParam("descricao") String descricao,
            @BeanParam @Valid PaginacaoQueryDTO paginacao){
        PaginaResponseDTO<TemplateResponseDTO> templates =
                service.findByDescricaoPaginado(
                        descricao, paginacao.pagina(), paginacao.tamanho());
        LOG.debugf("Templates pesquisados por descrição; quantidade=%d", templates.conteudo().size());
        return templates;

    }

    @GET 
    @Operation(hidden = true)
    @Path ("/categoria/{categoria}")
    public PaginaResponseDTO<TemplateResponseDTO> buscarPorCategoria(
            @PathParam("categoria") String categoria,
            @BeanParam @Valid PaginacaoQueryDTO paginacao) {
        PaginaResponseDTO<TemplateResponseDTO> templates =
                service.findByCategoriaPaginado(
                        categoria, paginacao.pagina(), paginacao.tamanho());
        LOG.debugf("Templates pesquisados por categoria; quantidade=%d", templates.conteudo().size());
        return templates;
    }

    @GET 
    @Operation(hidden = true)
    @Path("/formato/{formato}")
    public PaginaResponseDTO<TemplateResponseDTO> buscarPorFormato(
            @PathParam ("formato") String formato,
            @BeanParam @Valid PaginacaoQueryDTO paginacao) {
        PaginaResponseDTO<TemplateResponseDTO> templates =
                service.findByFormatoPaginado(
                        formato, paginacao.pagina(), paginacao.tamanho());
        LOG.debugf("Templates pesquisados por formato; quantidade=%d", templates.conteudo().size());
        return templates;
    }

    @GET 
    @Operation(hidden = true)
    @Path("/autor/{autor}")
    public PaginaResponseDTO<TemplateResponseDTO> buscarPorAutor(
            @PathParam ("autor") String autor,
            @BeanParam @Valid PaginacaoQueryDTO paginacao){
        PaginaResponseDTO<TemplateResponseDTO> templates =
                service.findByAutorPaginado(autor, paginacao.pagina(), paginacao.tamanho());
        LOG.debugf("Templates pesquisados por autor; quantidade=%d", templates.conteudo().size());
        return templates;
    }

    @GET 
    @Operation(hidden = true)
    @Path ("/preco/{preco}")
    public PaginaResponseDTO<TemplateResponseDTO> buscarPorPreco(
            @PathParam ("preco") BigDecimal preco,
            @BeanParam @Valid PaginacaoQueryDTO paginacao) {
        PaginaResponseDTO<TemplateResponseDTO> templates =
                service.findByPrecoPaginado(preco, paginacao.pagina(), paginacao.tamanho());
        LOG.debugf("Templates pesquisados por preço; quantidade=%d", templates.conteudo().size());
        return templates;
    }

    @GET 
    @Operation(hidden = true)
    @Path ("/imagemUrl/{imagemUrl}")
    public PaginaResponseDTO<TemplateResponseDTO> buscarPorImagemUrl(
            @PathParam ("imagemUrl") String imagemUrl,
            @BeanParam @Valid PaginacaoQueryDTO paginacao) {
        PaginaResponseDTO<TemplateResponseDTO> templates =
                service.findByImagemUrlPaginado(
                        imagemUrl, paginacao.pagina(), paginacao.tamanho());
        LOG.debugf("Templates pesquisados por URL de imagem; quantidade=%d", templates.conteudo().size());
        return templates;
    }
}
