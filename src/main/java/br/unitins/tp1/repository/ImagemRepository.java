package br.unitins.tp1.repository;

import java.util.List;

import br.unitins.tp1.model.Imagem;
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
}