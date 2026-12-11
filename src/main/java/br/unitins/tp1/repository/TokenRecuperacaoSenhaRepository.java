package br.unitins.tp1.repository;

import java.time.LocalDateTime;
import java.util.Optional;

import br.unitins.tp1.model.TokenRecuperacaoSenha;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class TokenRecuperacaoSenhaRepository implements PanacheRepository<TokenRecuperacaoSenha> {

    public Optional<TokenRecuperacaoSenha> findByTokenHash(String tokenHash) {
        return find("tokenHash", tokenHash).firstResultOptional();
    }

    public int consumirSeDisponivel(String tokenHash, LocalDateTime instante) {
        return update("usadoEm = ?1 where tokenHash = ?2 and usadoEm is null and expiraEm > ?1",
                instante, tokenHash);
    }

    public void invalidarPendentesDoUsuario(Long usuarioId, LocalDateTime instante) {
        update("usadoEm = ?1 where usuario.id = ?2 and usadoEm is null", instante, usuarioId);
    }
}
