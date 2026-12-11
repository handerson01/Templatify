package br.unitins.tp1.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import javax.sql.DataSource;

import io.quarkus.arc.profile.IfBuildProfile;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;

@ApplicationScoped
@IfBuildProfile("dev")
public class DadosExemploBootstrap {

    private static final Logger LOG = Logger.getLogger(DadosExemploBootstrap.class);

    @Inject
    DataSource dataSource;

    void onStart(@Observes StartupEvent event) {
        carregar();
    }

    void carregar() {
        try (Connection connection = dataSource.getConnection();
                Statement statement = connection.createStatement()) {
            try (ResultSet resultado = statement.executeQuery("""
                    SELECT EXISTS (SELECT 1 FROM categoria)
                        OR EXISTS (SELECT 1 FROM criador)
                        OR EXISTS (SELECT 1 FROM formato)
                        OR EXISTS (SELECT 1 FROM precificacao)
                        OR EXISTS (SELECT 1 FROM template)
                        OR EXISTS (SELECT 1 FROM imagem)
                    """)) {
                if (!resultado.next()) {
                    throw new SQLException("A consulta do catálogo não retornou resultado.");
                }
                if (resultado.getBoolean(1)) {
                    LOG.info("Dados de exemplo não carregados: o catálogo já contém dados.");
                    return;
                }
            }
            try (InputStream input = getClass().getResourceAsStream("/import.sql")) {
                if (input == null) {
                    throw new IllegalStateException("Arquivo import.sql não encontrado.");
                }
                String sql = new String(input.readAllBytes(), StandardCharsets.UTF_8);
                statement.execute(sql);
            }
            LOG.info("Dados de exemplo carregados no catálogo de desenvolvimento.");
        } catch (IOException | SQLException exception) {
            throw new IllegalStateException("Não foi possível carregar os dados de exemplo.", exception);
        }
    }
}
