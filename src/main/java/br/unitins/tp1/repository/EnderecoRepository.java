package br.unitins.tp1.repository;

import java.util.List;

import br.unitins.tp1.dto.PaginaResponseDTO;
import br.unitins.tp1.model.Endereco;
import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.StatusConta;
import br.unitins.tp1.util.PaginacaoPanache;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class EnderecoRepository implements PanacheRepository<Endereco> {

    public List<Endereco> findByCliente(Long usuarioId) {
        return find("select e from Endereco e join fetch e.cliente c "
                + "join fetch e.municipio m join fetch m.estado "
                + "where c.id = ?1 order by e.id", usuarioId).list();
    }

    public Endereco findByIdAndCliente(Long enderecoId, Long usuarioId) {
        return find("select e from Endereco e join fetch e.cliente c "
                + "join fetch e.municipio m join fetch m.estado "
                + "where e.id = ?1 and c.id = ?2", enderecoId, usuarioId).firstResult();
    }

    public List<Endereco> findByClientesAtivos() {
        return find("select distinct e from Endereco e join fetch e.cliente c "
                + "join c.perfis perfil join fetch e.municipio m join fetch m.estado "
                + "where perfil = ?1 and c.status = ?2 order by e.id",
                Perfil.CLIENTE, StatusConta.ATIVA).list();
    }

    public Endereco findByIdAndClienteAtivo(Long enderecoId) {
        return find("select distinct e from Endereco e join fetch e.cliente c "
                + "join c.perfis perfil join fetch e.municipio m join fetch m.estado "
                + "where e.id = ?1 and perfil = ?2 and c.status = ?3",
                enderecoId, Perfil.CLIENTE, StatusConta.ATIVA).firstResult();
    }

    public PaginaResponseDTO<Endereco> findByClientePaginado(
            Long usuarioId, int pagina, int tamanho) {
        return PaginacaoPanache.consultar(
                find("cliente.id = ?1 order by id", usuarioId),
                pagina,
                tamanho);
    }

    public PaginaResponseDTO<Endereco> findByClientesAtivosPaginado(
            int pagina, int tamanho) {
        return PaginacaoPanache.consultar(
                find("select distinct e from Endereco e join e.cliente c "
                        + "join c.perfis perfil where perfil = ?1 and c.status = ?2 order by e.id",
                        Perfil.CLIENTE,
                        StatusConta.ATIVA),
                pagina,
                tamanho);
    }
}
