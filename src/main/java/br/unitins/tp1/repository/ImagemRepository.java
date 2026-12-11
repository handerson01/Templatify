package br.unitins.tp1.repository;

import java.util.List;

import br.unitins.tp1.dto.PaginaResponseDTO;
import br.unitins.tp1.model.Imagem;
import br.unitins.tp1.util.PaginacaoPanache;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ImagemRepository implements PanacheRepository<Imagem> {
    public List<Imagem> findByTemplate(Long idTemplate) {
        return find("template.id", idTemplate).list();
    }

    public List<Imagem> findByCriador(Long criadorId) {
        return find("template.autor.id", criadorId).list();
    }

    public List<Imagem> findByTemplateAndCriador(Long idTemplate, Long criadorId) {
        return find("template.id = ?1 and template.autor.id = ?2", idTemplate, criadorId).list();
    }

    public PaginaResponseDTO<Imagem> findAllPaginado(
            Long criadorId, int pagina, int tamanho) {
        return PaginacaoPanache.consultar(
                criadorId == null
                        ? find("order by id")
                        : find("template.autor.id = ?1 order by id", criadorId),
                pagina,
                tamanho);
    }

    public PaginaResponseDTO<Imagem> findByTemplatePaginado(
            Long idTemplate, Long criadorId, int pagina, int tamanho) {
        return PaginacaoPanache.consultar(
                criadorId == null
                        ? find("template.id = ?1 order by id", idTemplate)
                        : find(
                                "template.id = ?1 and template.autor.id = ?2 order by id",
                                idTemplate,
                                criadorId),
                pagina,
                tamanho);
    }
}