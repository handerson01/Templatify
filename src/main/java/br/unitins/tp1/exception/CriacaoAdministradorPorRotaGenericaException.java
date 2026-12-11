package br.unitins.tp1.exception;

public class CriacaoAdministradorPorRotaGenericaException extends RuntimeException {

    public CriacaoAdministradorPorRotaGenericaException() {
        super("Contas ADM devem ser criadas pela rota POST /auth/administradores.");
    }
}
