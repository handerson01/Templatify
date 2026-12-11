
package br.unitins.tp1.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Arrays;

import br.unitins.tp1.dto.PaginaResponseDTO;
import br.unitins.tp1.model.Template;
import br.unitins.tp1.util.PaginacaoPanache;

import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.hibernate.orm.panache.PanacheRepository;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class TemplateRepository implements PanacheRepository<Template> {

    public List<Template> findByNome(String nome) {
        return find("upper(nome) LIKE upper(?1)", "%" + nome + "%").list();
    }

    public List<Template> findByDescricao(String descricao) {
        return find("upper(descricao) LIKE upper(?1)", "%" + descricao + "%").list();
    }

    public List<Template> findByCategoria(String categoria) {
        return find("upper(categoria.nome) LIKE upper(?1)", "%" + categoria + "%").list();
    }

    public List<Template> findByFormato(String formato) {
        return find("upper(formato.nome) LIKE upper(?1)", "%" + formato + "%").list();
    }

    public List<Template> findByAutor(String autor) {
        return find("upper(autor.nome) LIKE upper(?1)", "%" + autor + "%").list();
    }

    public List<Template> findByPreco(BigDecimal preco) {
        return find("precificacao.valorBase = ?1", preco).list();
    }

    public List<Template> findByImagemUrl(String imagemUrl) {
        return find("select distinct t from Template t join t.imagens imagem " +
                "where upper(imagem.url) LIKE upper(?1)", "%" + imagemUrl + "%").list();
    }

    public List<Template> findAtivos(String nome) {
        if (nome == null || nome.isBlank()) {
            return find("ativo = true order by id").list();
        }
        return find("ativo = true and upper(nome) LIKE upper(?1) order by id",
                "%" + nome.trim() + "%").list();
    }

    public Template findAtivoById(Long id) {
        return find("id = ?1 and ativo = true", id).firstResult();
    }

    public PaginaResponseDTO<Template> findAllPaginado(Long autorId, int pagina, int tamanho) {
        PanacheQuery<Template> query = autorId == null
                ? find("order by id")
                : find("autor.id = ?1 order by id", autorId);
        return PaginacaoPanache.consultar(query, pagina, tamanho);
    }

    public PaginaResponseDTO<Template> findByNomePaginado(
            String nome, Long autorId, int pagina, int tamanho) {
        return paginar("upper(nome) LIKE upper(?1)", autorId, pagina, tamanho, "%" + nome + "%");
    }

    public PaginaResponseDTO<Template> findByDescricaoPaginado(
            String descricao, Long autorId, int pagina, int tamanho) {
        return paginar("upper(descricao) LIKE upper(?1)", autorId, pagina, tamanho, "%" + descricao + "%");
    }

    public PaginaResponseDTO<Template> findByCategoriaPaginado(
            String categoria, Long autorId, int pagina, int tamanho) {
        return paginar("upper(categoria.nome) LIKE upper(?1)", autorId, pagina, tamanho, "%" + categoria + "%");
    }

    public PaginaResponseDTO<Template> findByFormatoPaginado(
            String formato, Long autorId, int pagina, int tamanho) {
        return paginar("upper(formato.nome) LIKE upper(?1)", autorId, pagina, tamanho, "%" + formato + "%");
    }

    public PaginaResponseDTO<Template> findByAutorPaginado(
            String autor, Long autorId, int pagina, int tamanho) {
        return paginar("upper(autor.nome) LIKE upper(?1)", autorId, pagina, tamanho, "%" + autor + "%");
    }

    public PaginaResponseDTO<Template> findByPrecoPaginado(
            BigDecimal preco, Long autorId, int pagina, int tamanho) {
        return paginar("precificacao.valorBase = ?1", autorId, pagina, tamanho, preco);
    }

    public PaginaResponseDTO<Template> findByImagemUrlPaginado(
            String imagemUrl, Long autorId, int pagina, int tamanho) {
        String query = """
                select distinct t from Template t
                join t.imagens imagem
                where upper(imagem.url) LIKE upper(?1)
                """;
        Object[] parametros;
        if (autorId == null) {
            parametros = new Object[] { "%" + imagemUrl + "%" };
        } else {
            query += " and t.autor.id = ?2";
            parametros = new Object[] { "%" + imagemUrl + "%", autorId };
        }
        return PaginacaoPanache.consultar(
                find(query + " order by t.id", parametros), pagina, tamanho);
    }

    public PaginaResponseDTO<Template> findAtivosPaginado(
            String nome, int pagina, int tamanho) {
        PanacheQuery<Template> query;
        if (nome == null || nome.isBlank()) {
            query = find("ativo = true order by id");
        } else {
            query = find("ativo = true and upper(nome) LIKE upper(?1) order by id",
                    "%" + nome.trim() + "%");
        }
        return PaginacaoPanache.consultar(query, pagina, tamanho);
    }

    private PaginaResponseDTO<Template> paginar(
            String condicao, Long autorId, int pagina, int tamanho, Object... parametros) {
        String consulta = condicao;
        Object[] argumentos = parametros;
        if (autorId != null) {
            consulta += " and autor.id = ?" + (parametros.length + 1);
            argumentos = Arrays.copyOf(parametros, parametros.length + 1);
            argumentos[parametros.length] = autorId;
        }
        return PaginacaoPanache.consultar(
                find(consulta + " order by id", argumentos),
                pagina,
                tamanho);
    }

}