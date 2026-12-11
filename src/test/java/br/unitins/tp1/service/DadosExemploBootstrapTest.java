package br.unitins.tp1.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import javax.sql.DataSource;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DadosExemploBootstrapTest {

    private final DataSource dataSource = mock(DataSource.class);
    private final Connection connection = mock(Connection.class);
    private final Statement statement = mock(Statement.class);
    private final ResultSet resultado = mock(ResultSet.class);
    private final DadosExemploBootstrap bootstrap = new DadosExemploBootstrap();

    @BeforeEach
    void prepararBanco() throws SQLException {
        bootstrap.dataSource = dataSource;
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.createStatement()).thenReturn(statement);
        when(statement.executeQuery(anyString())).thenReturn(resultado);
        when(resultado.next()).thenReturn(true);
    }

    @Test
    void carregaArquivoQuandoCatalogoEstaVazio() throws SQLException {
        bootstrap.carregar();

        verify(statement).execute(contains("INSERT INTO template "));
    }

    @Test
    void preservaCatalogoQueJaContemDados() throws SQLException {
        when(resultado.getBoolean(1)).thenReturn(true);

        bootstrap.carregar();

        verify(statement, never()).execute(anyString());
    }

    @Test
    void informaErroDeBanco() throws SQLException {
        when(statement.execute(anyString())).thenThrow(new SQLException("falha"));

        assertThrows(IllegalStateException.class, bootstrap::carregar);
    }
}
