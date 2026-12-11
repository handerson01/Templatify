package br.unitins.tp1.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

class ProductionSecurityValidatorTest {

    @Test
    void senhaDoBancoPrecisaSerForteEmProducao() {
        assertThrows(IllegalStateException.class,
                () -> ProductionSecurityValidator.validarSenhaBanco("123456"));
        assertDoesNotThrow(
                () -> ProductionSecurityValidator.validarSenhaBanco("senha-banco-muito-segura"));
    }

    @Test
    void chavesJwtPrecisamSerConfiguradasSeparadamente() {
        assertThrows(IllegalStateException.class,
                () -> ProductionSecurityValidator.validarChavesJwt("", "public.pem"));
        assertThrows(IllegalStateException.class,
                () -> ProductionSecurityValidator.validarChavesJwt("same.pem", "same.pem"));
        assertDoesNotThrow(
                () -> ProductionSecurityValidator.validarChavesJwt("private.pem", "public.pem"));
    }

    @Test
    void corsAceitaSomenteOrigensHttpsExatasEmProducao() {
        assertDoesNotThrow(() -> ProductionSecurityValidator.validarOrigensCors(
                List.of("https://app.templatify.com", "https://admin.templatify.com:8443")));

        assertThrows(IllegalStateException.class,
                () -> ProductionSecurityValidator.validarOrigensCors(List.of()));
        assertThrows(IllegalStateException.class,
                () -> ProductionSecurityValidator.validarOrigensCors(List.of("*")));
        assertThrows(IllegalStateException.class,
                () -> ProductionSecurityValidator.validarOrigensCors(
                        List.of("http://app.templatify.com")));
        assertThrows(IllegalStateException.class,
                () -> ProductionSecurityValidator.validarOrigensCors(
                        List.of("https://app.templatify.com/caminho")));
    }
}
