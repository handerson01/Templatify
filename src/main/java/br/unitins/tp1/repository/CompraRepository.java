package br.unitins.tp1.repository;

import java.util.List;

import br.unitins.tp1.dto.PaginaResponseDTO;
import br.unitins.tp1.model.Compra;
import br.unitins.tp1.util.PaginacaoPanache;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class CompraRepository implements PanacheRepository<Compra> {

    public List<Compra> findByCliente(Long clienteId) {
        return find("select distinct c from Compra c left join fetch c.itens i "
                + "left join fetch i.template where c.cliente.id = ?1 "
                + "order by c.dataCompra desc, c.id desc", clienteId).list();
    }

    public Compra findByIdAndCliente(Long compraId, Long clienteId) {
        return find("select distinct c from Compra c left join fetch c.itens i "
                + "left join fetch i.template where c.id = ?1 and c.cliente.id = ?2",
                compraId, clienteId).firstResult();
    }

    public PaginaResponseDTO<Compra> findByClientePaginado(
            Long clienteId, int pagina, int tamanho) {
        return PaginacaoPanache.consultar(
                find("cliente.id = ?1 order by dataCompra desc, id desc", clienteId),
                pagina,
                tamanho);
    }

    public PaginaResponseDTO<Compra> findTodasPaginado(int pagina, int tamanho) {
        return PaginacaoPanache.consultar(
                find("order by dataCompra desc, id desc"),
                pagina,
                tamanho);
    }
}
