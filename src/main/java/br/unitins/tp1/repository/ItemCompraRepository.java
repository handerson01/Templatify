package br.unitins.tp1.repository;

import br.unitins.tp1.model.ItemCompra;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ItemCompraRepository implements PanacheRepository<ItemCompra> {

    public boolean existsByTemplate(Long templateId) {
        return count("template.id", templateId) > 0;
    }
}
