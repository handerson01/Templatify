package br.unitins.tp1.repository;

import java.util.List;

import br.unitins.tp1.dto.PaginaResponseDTO;
import br.unitins.tp1.model.ItemListaDesejo;
import br.unitins.tp1.util.PaginacaoPanache;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ListaDesejoRepository implements PanacheRepository<ItemListaDesejo> {

    public List<ItemListaDesejo> findByUsuario(Long usuarioId) {
        return find("select distinct i from ItemListaDesejo i "
                + "join fetch i.template t left join fetch t.imagens "
                + "where i.usuario.id = ?1 order by i.adicionadoEm desc, i.id desc",
                usuarioId).list();
    }

    public boolean existsByUsuarioAndTemplate(Long usuarioId, Long templateId) {
        return count("usuario.id = ?1 and template.id = ?2", usuarioId, templateId) > 0;
    }

    public boolean deleteByUsuarioAndTemplate(Long usuarioId, Long templateId) {
        return delete("usuario.id = ?1 and template.id = ?2", usuarioId, templateId) > 0;
    }

    public long deleteByTemplate(Long templateId) {
        return delete("template.id = ?1", templateId);
    }

    public PaginaResponseDTO<ItemListaDesejo> findByUsuarioPaginado(
            Long usuarioId, int pagina, int tamanho) {
        return PaginacaoPanache.consultar(
                find("usuario.id = ?1 order by adicionadoEm desc, id desc", usuarioId),
                pagina,
                tamanho);
    }
}
