package br.unitins.tp1.repository;

import java.util.Optional;
import java.util.List;
import java.util.Locale;

import br.unitins.tp1.dto.PaginaResponseDTO;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.StatusConta;
import br.unitins.tp1.util.PaginacaoPanache;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class UsuarioRepository implements PanacheRepository<Usuario> {

    public Optional<Usuario> findByLogin(String login) {
        return find("login", login).firstResultOptional();
    }

    public Optional<Usuario> findByEmail(String email) {
        return find("lower(email)", email.toLowerCase(Locale.ROOT)).firstResultOptional();
    }

    public boolean emailEmUsoPorOutraConta(String email, Long usuarioId) {
        return count("lower(email) = ?1 and id <> ?2", email.toLowerCase(Locale.ROOT), usuarioId) > 0;
    }

    public boolean cpfEmUso(String cpf) {
        return count("cpf", cpf) > 0;
    }

    public boolean cpfEmUsoPorOutraConta(String cpf, Long usuarioId) {
        return count("cpf = ?1 and id <> ?2", cpf, usuarioId) > 0;
    }

    public List<Usuario> findSolicitacoesCriadorPendentes() {
        return find("status = ?1 and criador is not null", StatusConta.PENDENTE).list();
    }

    public List<Usuario> findClientes() {
        return find("select distinct u from Usuario u join u.perfis perfil where perfil = ?1 order by u.id",
                Perfil.CLIENTE).list();
    }

    public PaginaResponseDTO<Usuario> findSolicitacoesCriadorPendentesPaginado(
            int pagina, int tamanho) {
        return PaginacaoPanache.consultar(
                find("status = ?1 and criador is not null order by id", StatusConta.PENDENTE),
                pagina,
                tamanho);
    }

    public PaginaResponseDTO<Usuario> findClientesPaginado(int pagina, int tamanho) {
        return PaginacaoPanache.consultar(
                find("select distinct u from Usuario u join u.perfis perfil "
                        + "where perfil = ?1 order by u.id", Perfil.CLIENTE),
                pagina,
                tamanho);
    }

}
