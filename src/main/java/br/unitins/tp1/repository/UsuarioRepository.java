package br.unitins.tp1.repository;

import java.util.Optional;
import java.util.List;

import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.model.StatusConta;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class UsuarioRepository implements PanacheRepository<Usuario> {

    public Optional<Usuario> findByLogin(String login) {
        return find("login", login).firstResultOptional();
    }

    public List<Usuario> findSolicitacoesCriadorPendentes() {
        return find("status = ?1 and criador is not null", StatusConta.PENDENTE).list();
    }

}
