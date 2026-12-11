package br.unitins.tp1.repository;

import java.util.List;

import br.unitins.tp1.model.Estado;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class EstadoRepository implements PanacheRepository<Estado> {

    public List<Estado> listarOrdenados() {
        return find("order by nome").list();
    }

    public Estado findByCodigoIbge(Long codigoIbge) {
        return find("codigoIbge", codigoIbge).firstResult();
    }
}
