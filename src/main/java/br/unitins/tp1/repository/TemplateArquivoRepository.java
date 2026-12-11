package br.unitins.tp1.repository;

import java.util.List;
import br.unitins.tp1.dto.PaginaResponseDTO;
import br.unitins.tp1.model.TemplateArquivo;
import br.unitins.tp1.util.PaginacaoPanache;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class TemplateArquivoRepository implements PanacheRepository<TemplateArquivo> {

    public List<TemplateArquivo> findByNome(String nome) {
        return find("UPPER(nome) LIKE UPPER(?1)", "%" + nome + "%").list();
    }

    public List<TemplateArquivo> findAllByAutor(Long autorId) {
        return find("autor.id", autorId).list();
    }

    public List<TemplateArquivo> findByNomeAndAutor(String nome, Long autorId) {
        return find("autor.id = ?1 and upper(nome) LIKE upper(?2)", autorId, "%" + nome + "%").list();
    }

    public PaginaResponseDTO<TemplateArquivo> findAllPaginado(
            Long autorId, int pagina, int tamanho) {
        return PaginacaoPanache.consultar(
                autorId == null
                        ? find("order by id")
                        : find("autor.id = ?1 order by id", autorId),
                pagina,
                tamanho);
    }

    public PaginaResponseDTO<TemplateArquivo> findByNomePaginado(
            String nome, Long autorId, int pagina, int tamanho) {
        return PaginacaoPanache.consultar(
                autorId == null
                        ? find("upper(nome) LIKE upper(?1) order by id", "%" + nome + "%")
                        : find("autor.id = ?1 and upper(nome) LIKE upper(?2) order by id",
                                autorId, "%" + nome + "%"),
                pagina,
                tamanho);
    }
}
