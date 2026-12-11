package br.unitins.tp1.repository;

import java.util.List;

import br.unitins.tp1.dto.PaginaResponseDTO;
import br.unitins.tp1.model.Municipio;
import br.unitins.tp1.util.PaginacaoPanache;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class MunicipioRepository implements PanacheRepository<Municipio> {

    public List<Municipio> findByEstado(Long estadoId) {
        return find("select m from Municipio m join fetch m.estado where m.estado.id = ?1 order by m.nome",
                estadoId).list();
    }

    public Municipio findByCodigoIbge(Long codigoIbge) {
        return find("codigoIbge", codigoIbge).firstResult();
    }

    public PaginaResponseDTO<Municipio> findByEstadoPaginado(
            Long estadoId, int pagina, int tamanho) {
        return PaginacaoPanache.consultar(
                find("estado.id = ?1 order by nome, id", estadoId),
                pagina,
                tamanho);
    }
}
