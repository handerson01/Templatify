package br.unitins.tp1;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.UUID;

import javax.sql.DataSource;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;

@QuarkusTest
class FlywaySchemaTest {

    @Inject
    DataSource dataSource;

    @Test
    void migracoesAplicamLimitesEProtegemAtivo() throws SQLException {
        try (Connection connection = dataSource.getConnection();
                Statement statement = connection.createStatement()) {
            try (ResultSet rs = statement.executeQuery("""
                    SELECT table_name, column_name, character_maximum_length
                    FROM information_schema.columns
                    WHERE table_schema = current_schema()
                      AND (table_name, column_name) IN (
                          ('template', 'descricao'), ('templatearquivo', 'arquivourl'),
                          ('templatenuvem', 'urlacesso'), ('imagem', 'url'), ('imagem', 'descricao'))
                    """)) {
                int count = 0;
                while (rs.next()) {
                    int expected = rs.getString("table_name").equals("imagem") ? 500 : 1000;
                    assertTrue(rs.getInt("character_maximum_length") >= expected);
                    count++;
                }
                assertEquals(5, count);
            }

            SQLException error = assertThrows(SQLException.class, () -> statement.executeUpdate("""
                    INSERT INTO template (ativo, id_categoria, id_autor, id_formato, id_precificacao)
                    VALUES (NULL, 1, 1, 1, 1)
                    """));
            assertEquals("23502", error.getSQLState());
        }
    }

    @Test
    void camposLongosSaoPersistidosSemTruncamento() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            try {
                long categoria = inserirId(connection, "INSERT INTO categoria DEFAULT VALUES RETURNING id");
                long criador = inserirId(connection, "INSERT INTO criador DEFAULT VALUES RETURNING id");
                long formato = inserirId(connection, "INSERT INTO formato DEFAULT VALUES RETURNING id");
                long preco = inserirId(connection, "INSERT INTO precificacao DEFAULT VALUES RETURNING id");
                long arquivo = inserirTemplate(connection, categoria, criador, formato, preco);
                long nuvem = inserirTemplate(connection, categoria, criador, formato, preco);

                try (PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO templatearquivo (id, arquivourl) VALUES (?, ?)")) {
                    statement.setLong(1, arquivo);
                    statement.setString(2, "a".repeat(1000));
                    statement.executeUpdate();
                }
                try (PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO templatenuvem (id, urlacesso) VALUES (?, ?)")) {
                    statement.setLong(1, nuvem);
                    statement.setString(2, "b".repeat(1000));
                    statement.executeUpdate();
                }
                try (PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO imagem (id_template, url, descricao) VALUES (?, ?, ?)")) {
                    statement.setLong(1, arquivo);
                    statement.setString(2, "c".repeat(500));
                    statement.setString(3, "d".repeat(500));
                    statement.executeUpdate();
                }
                try (Statement statement = connection.createStatement();
                        ResultSet rs = statement.executeQuery("""
                                SELECT length(t.descricao), length(a.arquivourl),
                                       length(n.urlacesso), length(i.url), length(i.descricao)
                                FROM template t
                                JOIN templatearquivo a ON a.id = t.id
                                JOIN imagem i ON i.id_template = t.id
                                CROSS JOIN templatenuvem n
                                WHERE t.id = %d AND n.id = %d
                                """.formatted(arquivo, nuvem))) {
                    assertTrue(rs.next());
                    assertEquals(1000, rs.getInt(1));
                    assertEquals(1000, rs.getInt(2));
                    assertEquals(1000, rs.getInt(3));
                    assertEquals(500, rs.getInt(4));
                    assertEquals(500, rs.getInt(5));
                }
            } finally {
                connection.rollback();
            }
        }
    }

    @Test
    void unicidadeDeCpfIgnoraValoresNulosEVazios() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO templatify_usuario (login, senha, cpf) VALUES (?, ?, ?)")) {
                String prefixo = UUID.randomUUID().toString();
                String[] cpfs = { null, null, "", "", "   ", "   ", "00000000000" };
                for (int i = 0; i < cpfs.length; i++) {
                    statement.setString(1, prefixo + i);
                    statement.setString(2, "teste");
                    statement.setString(3, cpfs[i]);
                    assertEquals(1, statement.executeUpdate());
                }

                statement.setString(1, prefixo + "duplicado");
                statement.setString(3, "00000000000");
                SQLException error = assertThrows(SQLException.class, statement::executeUpdate);
                assertEquals("23505", error.getSQLState());
            } finally {
                connection.rollback();
            }
        }
    }

    @Test
    void migracaoV3NaoMantemColunasLegadasRedundantes() throws SQLException {
        try (Connection connection = dataSource.getConnection();
                Statement statement = connection.createStatement();
                ResultSet resultSet = statement.executeQuery("""
                        SELECT count(*) AS quantidade
                        FROM information_schema.columns
                        WHERE table_schema = current_schema()
                          AND (table_name = 'template'
                               AND column_name IN ('preco', 'formato', 'imagemurl')
                               OR table_name = 'estado'
                               AND column_name IN ('datacriacao', 'dataatualizacao'))
                        """)) {
            assertTrue(resultSet.next());
            assertEquals(0, resultSet.getInt("quantidade"));
        }
    }

    @Test
    void migracaoV4RemoveChecksumDoArquivo() throws SQLException {
        try (Connection connection = dataSource.getConnection();
                Statement statement = connection.createStatement();
                ResultSet resultSet = statement.executeQuery("""
                        SELECT count(*)
                        FROM information_schema.columns
                        WHERE table_schema = current_schema()
                          AND table_name = 'templatearquivo'
                          AND column_name = 'checksum'
                        """)) {
            assertTrue(resultSet.next());
            assertEquals(0, resultSet.getInt(1));
        }
    }

    private long inserirId(Connection connection, String sql) throws SQLException {
        try (Statement statement = connection.createStatement();
                ResultSet rs = statement.executeQuery(sql)) {
            assertTrue(rs.next());
            return rs.getLong(1);
        }
    }

    private long inserirTemplate(Connection connection, long categoria, long criador, long formato, long preco)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("""
                INSERT INTO template (nome, descricao, ativo, id_categoria, id_autor, id_formato, id_precificacao)
                VALUES ('Teste', ?, true, ?, ?, ?, ?) RETURNING id
                """)) {
            statement.setString(1, "e".repeat(1000));
            statement.setLong(2, categoria);
            statement.setLong(3, criador);
            statement.setLong(4, formato);
            statement.setLong(5, preco);
            try (ResultSet rs = statement.executeQuery()) {
                assertTrue(rs.next());
                return rs.getLong(1);
            }
        }
    }
}
