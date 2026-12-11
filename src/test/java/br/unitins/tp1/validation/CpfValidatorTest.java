package br.unitins.tp1.validation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CpfValidatorTest {

    private final CpfValidator validator = new CpfValidator();

    @Test
    void aceitaCpfsComDigitosVerificadoresValidos() {
        assertTrue(validator.isValid("52998224725", null));
        assertTrue(validator.isValid("16899535009", null));
        assertTrue(validator.isValid("529.982.247-25", null));
        assertTrue(validator.isValid("168.995.350-09", null));
    }

    @Test
    void rejeitaCpfInvalidoOuComPontuacaoIncorreta() {
        assertFalse(validator.isValid("52998224724", null));
        assertFalse(validator.isValid("00000000000", null));
        assertFalse(validator.isValid("11111111111", null));
        assertFalse(validator.isValid("529-982-247.25", null));
        assertFalse(validator.isValid("529.982.247.25", null));
        assertFalse(validator.isValid("529a982b247c25", null));
        assertFalse(validator.isValid("123", null));
    }
}
