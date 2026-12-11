package br.unitins.tp1.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class CpfValidator implements ConstraintValidator<CpfValido, String> {

    private static final String CPF_SEM_MASCARA = "\\d{11}";
    private static final String CPF_COM_MASCARA = "\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2}";

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) {
            return false;
        }

        String cpf = value.replaceAll("\\D", "");
        boolean formatoValido = value.matches(CPF_SEM_MASCARA)
                || value.matches(CPF_COM_MASCARA);
        if (!formatoValido || todosDigitosIguais(cpf)) {
            return false;
        }

        int primeiro = calcularDigito(cpf, 9, 10);
        int segundo = calcularDigito(cpf, 10, 11);
        return primeiro == Character.digit(cpf.charAt(9), 10)
                && segundo == Character.digit(cpf.charAt(10), 10);
    }

    private boolean todosDigitosIguais(String cpf) {
        return cpf.chars().distinct().count() == 1;
    }

    private int calcularDigito(String cpf, int tamanho, int pesoInicial) {
        int soma = 0;
        for (int i = 0; i < tamanho; i++) {
            soma += Character.digit(cpf.charAt(i), 10) * (pesoInicial - i);
        }
        int resto = (soma * 10) % 11;
        return resto == 10 ? 0 : resto;
    }
}
