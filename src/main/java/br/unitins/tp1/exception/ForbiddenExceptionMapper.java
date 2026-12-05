package br.unitins.tp1.exception;

import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class ForbiddenExceptionMapper extends AbstractProblemDetailsMapper
        implements ExceptionMapper<ForbiddenException> {

    @Override
    public Response toResponse(ForbiddenException exception) {
        return problem(
                "urn:templatify:problem:forbidden",
                "Acesso negado",
                Response.Status.FORBIDDEN.getStatusCode(),
                "Seu perfil não tem permissão para executar esta operação.",
                null);
    }
}
