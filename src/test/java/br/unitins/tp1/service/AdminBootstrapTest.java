package br.unitins.tp1.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class AdminBootstrapTest {

    @Test
    void desenvolvimentoSemBootstrapPermaneceSemAdministrador() {
        assertDoesNotThrow(() -> AdminBootstrap.validarCredenciais("", "", false, 8));
    }

    @Test
    void bootstrapObrigatorioNaoAceitaCredenciaisAusentes() {
        assertThrows(IllegalStateException.class,
                () -> AdminBootstrap.validarCredenciais("", "", true, 12));
    }

    @Test
    void bootstrapNaoAceitaSenhaFraca() {
        assertThrows(IllegalStateException.class,
                () -> AdminBootstrap.validarCredenciais("admin", "curta", true, 12));
    }

    @Test
    void bootstrapAceitaCredenciaisComTamanhoMinimo() {
        assertDoesNotThrow(
                () -> AdminBootstrap.validarCredenciais("admin", "senha-segura-123", true, 12));
    }
}
