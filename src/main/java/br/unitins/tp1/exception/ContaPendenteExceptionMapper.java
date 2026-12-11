package br.unitins.tp1.exception;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class ContaPendenteExceptionMapper extends AbstractProblemDetailsMapper
        implements ExceptionMapper<ContaPendenteException> {

    @Override
    public Response toResponse(ContaPendenteException exception) {
        return problem(
                "urn:templatify:problem:account-pending",
                "Conta aguardando aprovação",
                Response.Status.FORBIDDEN.getStatusCode(),
                "Sua conta precisa ser aprovada pelo administrador.",
                null);
    }
}
