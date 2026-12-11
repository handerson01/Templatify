package br.unitins.tp1.dto;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import jakarta.validation.Validation;

class TemplateArquivoDTOValidationTest {

    @Test
    void urlDeArquivoAceitaAteMilCaracteres() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            var urlValida = new TemplateArquivoDTO(
                    "Nome", "Descrição", 1L, 1L, 1L, 1L, true, "a".repeat(1000), 1L, null);
            var urlLonga = new TemplateArquivoDTO(
                    "Nome", "Descrição", 1L, 1L, 1L, 1L, true, "a".repeat(1001), 1L, null);

            assertTrue(validator.validate(urlValida).isEmpty());
            assertFalse(validator.validateProperty(urlLonga, "arquivoUrl").isEmpty());
        }
    }
}
